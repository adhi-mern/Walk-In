@echo off
title WalkIn.IN
color 0A
echo  Building and starting WalkIn.IN in one step...
echo.
call build.bat
if errorlevel 1 exit /b 1
call run.bat
