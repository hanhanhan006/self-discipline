@echo off
chcp 65001 >nul 2>&1
cd /d "%~dp0"
title 大学生自律打卡系统

echo.
echo ================================================
echo   大学生自律打卡系统 - 一键启动
echo ================================================
echo.

REM ====== 第1步：重建 Python 虚拟环境 ======
echo [1/7] 准备 Python 环境...
if exist "python-ai-service\.venv" (
    echo   清理旧虚拟环境...
    rmdir /s /q "python-ai-service\.venv" 2>nul
)

if exist "python-ai-service\.venv" (
    echo   [错误] 无法删除旧虚拟环境，请关闭相关程序后重试
    goto :end
)

set "PY312=C:\Users\Administrator\AppData\Roaming\uv\python\cpython-3.12.13-windows-x86_64-none\python.exe"
if not exist "%PY312%" (
    where py >nul 2>&1
    if errorlevel 1 (
        echo   [错误] 找不到 Python 3.12
        goto :end
    )
    set "PY312=py -3.12"
)

echo   创建虚拟环境...
"%PY312%" -m venv "python-ai-service\.venv"
if not exist "python-ai-service\.venv\Scripts\python.exe" (
    echo   [错误] 虚拟环境创建失败
    goto :end
)

echo   升级 pip...
"python-ai-service\.venv\Scripts\python.exe" -m pip install --upgrade pip -i https://mirrors.aliyun.com/pypi/simple/ --quiet 2>nul
echo   Python 环境就绪
echo.

REM ====== 第2步：安装 Python 依赖 ======
echo [2/7] 安装 Python 依赖（首次下载需几分钟）...
"python-ai-service\.venv\Scripts\python.exe" -m pip install -r "python-ai-service\requirements.txt" -i https://mirrors.aliyun.com/pypi/simple/ --trusted-host mirrors.aliyun.com
if errorlevel 1 (
    echo.
    echo   [错误] Python 依赖安装失败！
    echo   常见原因：网络不通 / 版本冲突
    goto :end
)
echo   Python 依赖安装完成
echo.

REM ====== 第3步：配置 AI 服务 .env ======
echo [3/7] 配置 AI 服务...
if not exist "python-ai-service\.env" (
    > "python-ai-service\.env" echo DASHSCOPE_API_KEY=sk-请替换为你的阿里百炼APIKey
    >> "python-ai-service\.env" echo CHROMA_PERSIST_DIR=./chroma_db
    >> "python-ai-service\.env" echo INTERNAL_TOKEN=internal-ai-service-token-2024
    >> "python-ai-service\.env" echo REDIS_URL=redis://localhost:6379/0
    echo   已生成 .env 配置文件
) else (
    echo   .env 已存在，跳过
)
echo.

REM ====== 第4步：安装前端依赖 ======
echo [4/7] 检查前端依赖...
if not exist "frontend\node_modules\vite" (
    echo   安装前端依赖...
    cd frontend
    call npm.cmd install --registry=https://registry.npmmirror.com
    cd ..
    if errorlevel 1 (
        echo   [错误] 前端依赖安装失败
        goto :end
    )
    echo   前端依赖安装完成
) else (
    echo   前端依赖已就绪
)
echo.

REM ====== 第5步：配置 Maven 镜像 ======
echo [5/7] 配置 Maven 镜像...
if not exist "%USERPROFILE%\.m2" mkdir "%USERPROFILE%\.m2"
if not exist "%USERPROFILE%\.m2\settings.xml" (
    echo ^<^?xml version="1.0" encoding="UTF-8"^?^> > "%USERPROFILE%\.m2\settings.xml"
    echo ^<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"^> >> "%USERPROFILE%\.m2\settings.xml"
    echo   ^<mirrors^> >> "%USERPROFILE%\.m2\settings.xml"
    echo     ^<mirror^> >> "%USERPROFILE%\.m2\settings.xml"
    echo       ^<id^>aliyunmaven^</id^> >> "%USERPROFILE%\.m2\settings.xml"
    echo       ^<mirrorOf^>central^</mirrorOf^> >> "%USERPROFILE%\.m2\settings.xml"
    echo       ^<name^>Aliyun Maven Mirror^</name^> >> "%USERPROFILE%\.m2\settings.xml"
    echo       ^<url^>https://maven.aliyun.com/repository/public^</url^> >> "%USERPROFILE%\.m2\settings.xml"
    echo     ^</mirror^> >> "%USERPROFILE%\.m2\settings.xml"
    echo   ^</mirrors^> >> "%USERPROFILE%\.m2\settings.xml"
    echo ^</settings^> >> "%USERPROFILE%\.m2\settings.xml"
    echo   已配置 Maven 阿里云镜像
) else (
    echo   Maven 镜像已配置
)
echo.

REM ====== 第6步：检查数据库和 Redis ======
echo [6/7] 检查基础服务...
netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 (
    echo   [警告] MySQL (3306) 未启动，Java 后端将无法连接数据库
) else (
    echo   MySQL 运行中
)

netstat -ano | findstr ":6379 " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 (
    echo   [警告] Redis (6379) 未启动，部分功能可能不可用
) else (
    echo   Redis 运行中
)
echo.

REM ====== 第7步：启动所有服务 ======
echo [7/7] 启动服务...
echo.

set "MAVEN_CMD=D:\apache-maven-3.9.16\bin\mvn.cmd"
if not exist "%MAVEN_CMD%" set "MAVEN_CMD=mvn.cmd"

start "AI Service (8000)" cmd /k "cd /d %~dp0python-ai-service && chcp 65001 >nul && set PYTHONIOENCODING=utf-8 && .venv\Scripts\python.exe main.py"
echo   [启动] AI 服务 (端口 8000)

start "Java Backend (8080)" cmd /k "cd /d %~dp0java-backend && chcp 65001 >nul && %MAVEN_CMD% spring-boot:run"
echo   [启动] Java 后端 (端口 8080)

start "Frontend (3000)" cmd /k "cd /d %~dp0frontend && npm.cmd run dev"
echo   [启动] 前端 (端口 3000)

if exist "python-ai-service\.venv\Scripts\celery.exe" (
    start "Celery Worker" cmd /k "cd /d %~dp0python-ai-service && chcp 65001 >nul && .venv\Scripts\celery.exe -A celery_config worker --loglevel=info --pool=solo"
    echo   [启动] Celery Worker
)

echo.
echo ================================================
echo   服务正在启动，请稍等片刻...
echo ================================================
echo.
echo   前端页面:    http://localhost:3000
echo   后端接口:    http://localhost:8080/api
echo   AI 服务文档:  http://localhost:8000/docs
echo.
echo   停止服务请使用 停止.bat
echo.
goto :end

:end
pause
