@echo off
echo ==========================================
echo      Starting CodeToDoc (Test Run)
echo ==========================================

cd /d "%~dp0"

echo [Running] mvn javafx:run...
call mvn javafx:run

if %errorlevel% neq 0 (
    echo.
    echo Application crashed or failed to start!
    pause
    exit /b %errorlevel%
)

echo.
echo Application closed.
pause
