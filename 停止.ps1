# Stop Services Script
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  Self-Discipline System - Stop Services" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Stop processes by port
Write-Host "[1/3] Stopping services by port..." -ForegroundColor Yellow

$ports = @(3000, 8080, 8000)
$portNames = @{3000 = "Frontend"; 8080 = "Java Backend"; 8000 = "AI Service"}

foreach ($port in $ports) {
    $name = $portNames[$port]
    Write-Host "  Stopping $name (port $port)..."
    $connections = netstat -ano | Select-String ":$port " | Select-String "LISTENING"
    if ($connections) {
        foreach ($conn in $connections) {
            $parts = $conn.Line.Trim() -split '\s+'
            $procId = $parts[-1]
            if ($procId -match '^\d+$') {
                try {
                    Stop-Process -Id $procId -Force -ErrorAction Stop
                    Write-Host "    Killed process PID: $procId" -ForegroundColor Green
                } catch {
                    Write-Host "    Failed to kill process PID: $procId" -ForegroundColor Red
                }
            }
        }
    } else {
        Write-Host "    Port $port not in use, skipped"
    }
}

Write-Host ""
Write-Host "[2/3] Cleaning up residual processes..." -ForegroundColor Yellow
Start-Sleep -Seconds 2

$processNames = @("java", "node", "python")
foreach ($procName in $processNames) {
    $procs = Get-Process -Name $procName -ErrorAction SilentlyContinue
    if ($procs) {
        Write-Host "  Cleaning residual $procName processes..."
        foreach ($proc in $procs) {
            try {
                Stop-Process -Id $proc.Id -Force -ErrorAction Stop
            } catch {}
        }
    }
}

Write-Host ""
Write-Host "[3/3] Verifying port release..." -ForegroundColor Yellow
Start-Sleep -Seconds 2

$allReleased = $true
foreach ($port in $ports) {
    $connections = netstat -ano | Select-String ":$port " | Select-String "LISTENING"
    if ($connections) {
        Write-Host "  [WARN] Port $port still in use" -ForegroundColor Red
        $allReleased = $false
    } else {
        Write-Host "  Port $port released" -ForegroundColor Green
    }
}

Write-Host ""
if ($allReleased) {
    Write-Host "================================================" -ForegroundColor Green
    Write-Host "  All services stopped, ports released" -ForegroundColor Green
    Write-Host "================================================" -ForegroundColor Green
} else {
    Write-Host "================================================" -ForegroundColor Yellow
    Write-Host "  Some ports still in use, please check manually" -ForegroundColor Yellow
    Write-Host "================================================" -ForegroundColor Yellow
}
Write-Host ""
Start-Sleep -Seconds 3
