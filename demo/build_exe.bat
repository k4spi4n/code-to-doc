@echo off
setlocal
echo ==========================================
echo      Building CodeToDoc Distribution
echo ==========================================

cd /d "%~dp0"

echo [1/3] Maven Clean and Package...
call mvn clean package
if %errorlevel% neq 0 (
    echo Maven build failed!
    pause
    exit /b %errorlevel%
)

echo [2/3] Preparing Distribution Directory...
rmdir /s /q target\dist-libs 2>nul
mkdir target\dist-libs
copy target\demo-1.0-SNAPSHOT.jar target\dist-libs\
call mvn dependency:copy-dependencies -DoutputDirectory=target\dist-libs -DincludeScope=runtime
if %errorlevel% neq 0 (
    echo Dependency copy failed!
    pause
    exit /b %errorlevel%
)

rem Remove test-only jars
del /q target\dist-libs\junit-*.jar 2>nul
del /q target\dist-libs\opentest4j-*.jar 2>nul
del /q target\dist-libs\apiguardian-api-*.jar 2>nul

echo [3/3] Generating Application and Installer with jpackage...
rmdir /s /q dist 2>nul
rmdir /s /q target\jpackage-temp 2>nul
mkdir target\jpackage-temp

echo Creating Application Image...
jpackage ^
 --type app-image ^
 --dest dist ^
 --name CodeToDoc ^
 --input target\dist-libs ^
 --main-jar demo-1.0-SNAPSHOT.jar ^
 --main-class com.example.CodeToDocApp ^
 --temp target/jpackage-temp

if %errorlevel% neq 0 (
    echo jpackage app-image failed!
    pause
    exit /b %errorlevel%
)

echo Creating EXE Installer...
rmdir /s /q target\jpackage-temp 2>nul
mkdir target\jpackage-temp

jpackage ^
 --type exe ^
 --dest dist ^
 --name CodeToDocInstaller ^
 --input target\dist-libs ^
 --main-jar demo-1.0-SNAPSHOT.jar ^
 --main-class com.example.CodeToDocApp ^
 --win-shortcut ^
 --win-menu ^
 --temp target/jpackage-temp

if %errorlevel% neq 0 (
    echo jpackage installer failed!
    pause
    exit /b %errorlevel%
)

echo.
echo ==========================================
echo        Build Success!
echo ==========================================
echo The application image is in: %~dp0dist\CodeToDoc
echo The EXE installer is in: %~dp0dist\CodeToDocInstaller.exe
echo.
pause
