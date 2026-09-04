# Start Services Script
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  Self-Discipline System - Start Services" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Helper function: check if port is in use
function Test-PortInUse($port) {
    $conn = netstat -ano | Select-String ":$port " | Select-String "LISTENING"
    return ($conn -ne $null)
}

# Helper function: wait for port to be ready
function Wait-PortReady($port, $timeoutSec) {
    $elapsed = 0
    while ($elapsed -lt $timeoutSec) {
        if (Test-PortInUse $port) { return $true }
        Start-Sleep -Seconds 2
        $elapsed += 2
    }
    return $false
}

# ==================== Step 1: Check and clean port usage ====================
Write-Host "[1/6] Checking port usage..." -ForegroundColor Yellow
$portsCleaned = $false

foreach ($port in @(3000, 8080, 8000)) {
    if (Test-PortInUse $port) {
        Write-Host "  Port $port is in use, cleaning..."
        $connections = netstat -ano | Select-String ":$port " | Select-String "LISTENING"
        foreach ($conn in $connections) {
            $parts = $conn.Line.Trim() -split '\s+'
            $procId = $parts[-1]
            if ($procId -match '^\d+$') {
                try { Stop-Process -Id $procId -Force -ErrorAction Stop } catch {}
            }
        }
        $portsCleaned = $true
    }
}

if ($portsCleaned) {
    Write-Host "  Waiting for ports to release..."
    Start-Sleep -Seconds 3
}
Write-Host "  Port check completed"
Write-Host ""

# ==================== Step 2: Python environment ====================
Write-Host "[2/6] Checking Python environment..." -ForegroundColor Yellow

# Auto-detect Python (no hardcoded paths)
$pythonCmd = $null
if (Get-Command python -ErrorAction SilentlyContinue) { $pythonCmd = "python" }
if (-not $pythonCmd -and (Get-Command py -ErrorAction SilentlyContinue)) { $pythonCmd = "py" }

if (-not $pythonCmd) {
    Write-Host "  [ERROR] Python not found. Please install Python 3.10+ and add to PATH" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

$pyVer = & $pythonCmd --version 2>&1
Write-Host "  Python version: $pyVer"

# Create venv only if it doesn't exist (do NOT delete and rebuild every time)
$venvPython = Join-Path $Root "python-ai-service\.venv\Scripts\python.exe"
if (-not (Test-Path $venvPython)) {
    Write-Host "  Creating virtual environment..."
    Push-Location (Join-Path $Root "python-ai-service")
    & $pythonCmd -m venv .venv
    Pop-Location
    if (-not (Test-Path $venvPython)) {
        Write-Host "  [ERROR] Failed to create virtual environment" -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
    Write-Host "  Virtual environment created"
} else {
    Write-Host "  Virtual environment exists, skipped"
}

# Install dependencies only if key package is missing
$fastapiCheck = & $venvPython -c "import fastapi" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "  Installing Python dependencies (first run may take a few minutes)..."
    & $venvPython -m pip install --upgrade pip -i https://mirrors.aliyun.com/pypi/simple/ --quiet 2>$null
    & $venvPython -m pip install -r (Join-Path $Root "python-ai-service\requirements.txt") -i https://mirrors.aliyun.com/pypi/simple/ --trusted-host mirrors.aliyun.com
    if ($LASTEXITCODE -ne 0) {
        Write-Host "  [ERROR] Python dependency installation failed, please check network" -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
    Write-Host "  Python dependencies installed"
} else {
    Write-Host "  Python dependencies ready"
}

# Generate .env only if it doesn't exist
$envFile = Join-Path $Root "python-ai-service\.env"
if (-not (Test-Path $envFile)) {
    $envContent = @"
AI_API_KEY=sk-replace-with-your-api-key
AI_API_BASE=https://dashscope.aliyuncs.com/compatible-mode/v1
AI_MODEL_NAME=qwen-turbo
DASHSCOPE_API_KEY=sk-replace-with-your-dashscope-key
CHROMA_PERSIST_DIR=./chroma_db
INTERNAL_TOKEN=internal-ai-service-token-2024
REDIS_URL=redis://localhost:6379/0
"@
    Set-Content -Path $envFile -Value $envContent -Encoding UTF8
    Write-Host "  .env config file generated (please fill in API Key)"
} else {
    Write-Host "  .env exists, skipped"
}
Write-Host ""

# ==================== Step 3: Maven configuration ====================
Write-Host "[3/6] Checking Maven configuration..." -ForegroundColor Yellow

# Auto-detect Maven (no hardcoded paths)
$mavenCmd = $null
if (Get-Command mvn -ErrorAction SilentlyContinue) { $mavenCmd = "mvn" }
if (-not $mavenCmd -and (Test-Path "D:\apache-maven-3.9.16\bin\mvn.cmd")) {
    $mavenCmd = "D:\apache-maven-3.9.16\bin\mvn.cmd"
}

if (-not $mavenCmd) {
    Write-Host "  [ERROR] Maven not found. Please install Maven and add to PATH" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

$mvnVer = & $mavenCmd -v 2>&1 | Select-String "Apache Maven"
Write-Host "  Maven version: $mvnVer"

# Generate and validate settings.xml (regenerate if format is wrong)
$m2Dir = Join-Path $env:USERPROFILE ".m2"
if (-not (Test-Path $m2Dir)) { New-Item -ItemType Directory -Path $m2Dir -Force | Out-Null }
$settingsFile = Join-Path $m2Dir "settings.xml"
$settingsValid = $false

if (Test-Path $settingsFile) {
    # Validate XML format: check for proper opening and closing tags
    $content = Get-Content $settingsFile -Raw
    if ($content -match '<settings' -and $content -match '</settings>') {
        $lineCount = (Get-Content $settingsFile).Count
        if ($lineCount -le 20) { $settingsValid = $true }
    }
}

if (-not $settingsValid) {
    Write-Host "  Regenerating Maven config (original config invalid or missing)..."
    $settingsContent = @"
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0">
  <mirrors>
    <mirror>
      <id>aliyunmaven</id>
      <mirrorOf>central</mirrorOf>
      <name>Aliyun Maven Mirror</name>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
"@
    Set-Content -Path $settingsFile -Value $settingsContent -Encoding UTF8
    Write-Host "  Maven config generated"
} else {
    Write-Host "  Maven config valid"
}
Write-Host ""

# ==================== Step 4: Frontend dependencies ====================
Write-Host "[4/6] Checking frontend dependencies..." -ForegroundColor Yellow
$vitePath = Join-Path $Root "frontend\node_modules\vite"
if (-not (Test-Path $vitePath)) {
    Write-Host "  Installing frontend dependencies (first run may take a few minutes)..."
    Push-Location (Join-Path $Root "frontend")
    & npm.cmd install --registry=https://registry.npmmirror.com
    Pop-Location
    if ($LASTEXITCODE -ne 0) {
        Write-Host "  [ERROR] Frontend dependency installation failed" -ForegroundColor Red
        Read-Host "Press Enter to exit"
        exit 1
    }
    Write-Host "  Frontend dependencies installed"
} else {
    Write-Host "  Frontend dependencies ready"
}
Write-Host ""

# ==================== Step 5: Check base services ====================
Write-Host "[5/6] Checking base services..." -ForegroundColor Yellow
if (Test-PortInUse 3306) {
    Write-Host "  MySQL is running"
} else {
    Write-Host "  [WARN] MySQL (3306) is not running, Java backend cannot connect to database" -ForegroundColor Yellow
}

if (Test-PortInUse 6379) {
    Write-Host "  Redis is running"
} else {
    Write-Host "  [INFO] Redis (6379) is not running, token blacklist will be degraded (does not affect login)" -ForegroundColor DarkGray
}
Write-Host ""

# ==================== Step 6: Start services ====================
Write-Host "[6/6] Starting services..." -ForegroundColor Yellow
Write-Host ""

# Start Python AI Service
Write-Host "  [1/3] Starting AI Service (port 8000)..."
Start-Process -FilePath "cmd.exe" -ArgumentList "/k", "chcp 65001 >nul && set PYTHONIOENCODING=utf-8 && .venv\Scripts\python.exe main.py" -WorkingDirectory "$Root\python-ai-service" -WindowStyle Normal
if (Wait-PortReady 8000 30) {
    Write-Host "  AI Service started successfully" -ForegroundColor Green
} else {
    Write-Host "  [WARN] AI Service startup timeout, please check AI Service window for errors" -ForegroundColor Yellow
}

# Start Java Backend
Write-Host "  [2/3] Starting Java Backend (port 8080)..."
Start-Process -FilePath "cmd.exe" -ArgumentList "/k", "chcp 65001 >nul && mvn.cmd spring-boot:run" -WorkingDirectory "$Root\java-backend" -WindowStyle Normal
if (Wait-PortReady 8080 60) {
    Write-Host "  Java Backend started successfully" -ForegroundColor Green
} else {
    Write-Host "  [WARN] Java Backend startup timeout, please check Java Backend window for errors" -ForegroundColor Yellow
    Write-Host "  Common causes: MySQL not running, database config error, port in use" -ForegroundColor DarkGray
}

# Start Frontend
Write-Host "  [3/3] Starting Frontend (port 3000)..."
Start-Process -FilePath "cmd.exe" -ArgumentList "/k", "npm.cmd run dev" -WorkingDirectory "$Root\frontend" -WindowStyle Normal
if (Wait-PortReady 3000 30) {
    Write-Host "  Frontend started successfully" -ForegroundColor Green
} else {
    Write-Host "  [WARN] Frontend startup timeout, please check Frontend window for errors" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Green
Write-Host "  Services started!" -ForegroundColor Green
Write-Host "================================================" -ForegroundColor Green
Write-Host ""
Write-Host "  Frontend:     http://localhost:3000"
Write-Host "  Backend API:  http://localhost:8080/api"
Write-Host "  AI API Docs:  http://localhost:8000/docs"
Write-Host ""
Write-Host "  To stop services, run 停止.bat"
Write-Host ""
Read-Host "Press Enter to exit"
