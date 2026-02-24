@echo off
REM Production Optimizer - Execute Script for Windows

setlocal enabledelayedexpansion

cd /d "%~dp0"

echo ===========================================
echo    Production Optimizer - Startup
echo ===========================================
echo.

REM Verificar se Maven está instalado
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven não encontrado. Instale Maven ou adicione ao PATH.
    pause
    exit /b 1
)

REM Compilar
echo [1/3] Compilando projeto...
call mvn clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Falha na compilação!
    pause
    exit /b 1
)

REM Localizar JAR
for /f "delims=" %%i in ('dir /b target\*.jar ^| find "production-optimizer" ^| find /v ".original"') do (
    set JAR_FILE=target\%%i
)

if "!JAR_FILE!"=="" (
    echo ERROR: JAR não encontrado em target/
    pause
    exit /b 1
)

echo [2/3] JAR encontrado: !JAR_FILE!
echo.

REM Executar
echo [3/3] Iniciando aplicação...
echo.
echo ====================================
echo Spring Boot iniciando na porta 8080
echo ====================================
echo.

java -jar "!JAR_FILE!"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Aplicação falhou ao iniciar
    echo Verifique se a porta 8080 está disponível
    pause
    exit /b 1
)

pause
