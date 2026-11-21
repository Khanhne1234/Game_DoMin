@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
call "%~dp0build.bat"
if errorlevel 1 (
    pause
    exit /b 1
)
java -cp "bin;lib\*" vn.edu.domin.App
if errorlevel 1 pause
