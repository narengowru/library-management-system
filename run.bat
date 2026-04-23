@echo off
title Library Management System
cd /d "%~dp0"

echo.
echo  =============================================
echo    Library Management System  - Launcher
echo  =============================================
echo.

:: ---- Step 1: Compile ----
echo  [1/2]  Compiling Java source files...
echo.
if not exist bin mkdir bin

javac -d bin src\*.java 2>&1

if %errorlevel% neq 0 (
    echo.
    echo  [ERROR]  Compilation failed!
    echo  Make sure the Java JDK is installed and 'javac' is on your PATH.
    echo  Download JDK from: https://adoptium.net
    echo.
    pause
    exit /b 1
)

echo  [OK]  Compilation successful!
echo.

:: ---- Step 2: Run ----
echo  [2/2]  Launching application...
echo.
java -cp bin Main

echo.
echo  Application closed.
pause
