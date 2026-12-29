@echo off
setlocal enabledelayedexpansion

cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo ERROR: javac not found. Please install JDK 17 or newer (e.g., JDK 23) and add its bin folder to PATH.
    exit /b 1
)

where jpackage >nul 2>nul
if errorlevel 1 (
    echo ERROR: jpackage not found. Please ensure JDK 17+ is installed.
    exit /b 1
)

set "APP_NAME=Station Vesper-9 - The Slow Fall"
set "JAR_NAME=Vesper9TheSlowFall.jar"

echo Compiling STATION VESPER-9: The Slow Fall...
if exist out rmdir /s /q out
if exist dist\input rmdir /s /q dist\input
if exist dist\windows rmdir /s /q dist\windows
mkdir out
mkdir dist\input
mkdir dist\windows

javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1

jar --create --file "dist\%JAR_NAME%" --main-class Main -C out .
if errorlevel 1 exit /b 1

copy /y "dist\%JAR_NAME%" dist\input\ >nul

echo Packaging self-contained Windows console executable (.exe)...
jpackage ^
    --type app-image ^
    --name "%APP_NAME%" ^
    --input dist\input ^
    --main-jar "%JAR_NAME%" ^
    --main-class Main ^
    --dest dist\windows ^
    --add-modules java.base ^
    --win-console ^
    --app-version 1.0.0 ^
    --description "STATION VESPER-9: The Slow Fall"
if errorlevel 1 exit /b 1

rmdir /s /q dist\input
echo.
echo Done! Self-contained Windows executable created at:
echo   dist\windows\%APP_NAME%\%APP_NAME%.exe
endlocal
