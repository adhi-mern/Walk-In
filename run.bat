@echo off
title WalkIn.IN - Running
color 0A
echo.
echo  Starting WalkIn.IN...
echo.

java -version >nul 2>&1
if errorlevel 1 (
    color 0C
    echo  ERROR: Java not found. Install from https://adoptium.net
    pause & exit /b 1
)

if not exist walkin-in.jar (
    color 0C
    echo  ERROR: walkin-in.jar not found!
    echo  Please run build.bat first.
    pause & exit /b 1
)

echo  Server starting at http://localhost:8080
echo  Browser will open automatically...
echo.
start "" /b cmd /c "timeout /t 3 /nobreak >nul && start http://localhost:8080"
java -jar walkin-in.jar
pause
