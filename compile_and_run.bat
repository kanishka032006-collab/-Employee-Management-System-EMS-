@echo off
setlocal
echo ============================================================
echo   Employee Management System (Java OOP Demonstration)
echo ============================================================
echo.

if not exist "bin" mkdir bin

echo [1/2] Compiling Java source files...
javac -d bin src/com/ems/*.java src/com/ems/model/*.java src/com/ems/util/*.java src/com/ems/service/*.java src/com/ems/cli/*.java src/com/ems/web/*.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)
echo [OK] Compilation successful!
echo.

echo [2/2] Launching Employee Management System...
echo Default Mode: Web Application (runs on http://localhost:8080)
echo Pass '--cli' as argument if you want the Terminal Console Menu.
echo.

if "%1"=="--cli" (
    java -cp bin com.ems.App --cli
) else (
    echo Opening Web Browser at http://localhost:8080 ...
    start http://localhost:8080
    java -cp bin com.ems.App
)

pause
