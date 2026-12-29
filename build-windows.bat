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

echo Compiling Bigger_Adventure...
if exist out rmdir /s /q out
if exist dist\input rmdir /s /q dist\input
if exist dist\windows rmdir /s /q dist\windows
mkdir out
mkdir dist\input
mkdir dist\windows

javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1

jar --create --file dist\BiggerAdventure.jar --main-class Main -C out .
if errorlevel 1 exit /b 1

copy /y dist\BiggerAdventure.jar dist\input\ >nul

echo Packaging self-contained Windows console executable (.exe)...
jpackage ^
    --type app-image ^
    --name BiggerAdventure ^
    --input dist\input ^
    --main-jar BiggerAdventure.jar ^
    --main-class Main ^
    --dest dist\windows ^
    --add-modules java.base ^
    --win-console ^
    --app-version 1.0.0 ^
    --description "Station Vesper-9: Bigger Adventure"
if errorlevel 1 exit /b 1

rmdir /s /q dist\input
echo.
echo Done! Self-contained Windows executable created at:
echo   dist\windows\BiggerAdventure\BiggerAdventure.exe
endlocal
