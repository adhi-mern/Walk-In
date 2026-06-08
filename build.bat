@echo off
title WalkIn.IN - Build
color 0A
echo.
echo  ==========================================
echo   WalkIn.IN - Build Script
echo  ==========================================
echo.

java -version >nul 2>&1
if errorlevel 1 (
    color 0C
    echo  ERROR: Java not found!
    echo  Download from: https://adoptium.net
    echo  Choose: Windows x64 - JDK 21 - .msi installer
    pause & exit /b 1
)

echo  [1/4] Cleaning old build...
if exist out rmdir /s /q out
if exist walkin-in.jar del walkin-in.jar
mkdir out

echo  [2/4] Compiling Java sources...
javac -d out -encoding UTF-8 ^
  src\com\walkin\Json.java ^
  src\com\walkin\HttpUtil.java ^
  src\com\walkin\SessionManager.java ^
  src\com\walkin\model\User.java ^
  src\com\walkin\model\Zone.java ^
  src\com\walkin\model\Job.java ^
  src\com\walkin\DataStore.java ^
  src\com\walkin\handler\StaticHandler.java ^
  src\com\walkin\handler\AuthHandler.java ^
  src\com\walkin\handler\JobHandler.java ^
  src\com\walkin\handler\AdminHandler.java ^
  src\com\walkin\Main.java

if errorlevel 1 (
    color 0C
    echo.
    echo  BUILD FAILED. Check errors above.
    pause & exit /b 1
)

echo  [3/4] Packaging JAR file...
echo Main-Class: com.walkin.Main> MANIFEST.MF
jar cfm walkin-in.jar MANIFEST.MF -C out . -C resources .

echo  [4/4] Cleaning temp files...
del MANIFEST.MF
rmdir /s /q out

echo.
echo  ==========================================
echo   BUILD SUCCESSFUL!  walkin-in.jar created
echo   Now double-click run.bat to start the app
echo  ==========================================
echo.
pause
