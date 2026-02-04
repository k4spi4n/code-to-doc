@echo off
setlocal
echo ==========================================
echo      Building CodeToDoc Distribution
echo ==========================================

cd /d "%~dp0"

echo [1/3] Maven Clean & Package...
call mvn clean package
if %errorlevel% neq 0 (
    echo Maven build failed!
    pause
    exit /b %errorlevel%
)

echo [2/3] Copying Dependencies...
call mvn dependency:copy-dependencies -DoutputDirectory=target/modules -DincludeScope=runtime
if %errorlevel% neq 0 (
    echo Dependency copy failed!
    pause
    exit /b %errorlevel%
)

echo [3/3] Generating EXE with jpackage...
rmdir /s /q dist 2>nul

set MODULE_PATH=target/modules;target/demo-1.0-SNAPSHOT.jar

jpackage ^
 --type app-image ^
 --dest dist ^
 --name CodeToDoc ^
 --module-path "%MODULE_PATH%" ^
 --module com.example.demo/com.example.CodeToDocApp ^
 --win-shortcut ^
 --win-menu ^
 --temp target/jpackage-temp

if %errorlevel% neq 0 (
    echo jpackage failed!
    pause
    exit /b %errorlevel%
)

echo.
echo ==========================================
echo        Build Success!
echo ==========================================
echo The application is located in: %~dp0dist\CodeToDoc
echo You can run CodeToDoc.exe inside that folder.
echo.
pause
