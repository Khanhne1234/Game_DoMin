@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"
if not exist "bin" mkdir "bin"
if errorlevel 1 exit /b 1
>"bin\sources.txt" (for /r "src" %%F in (*.java) do @(
    set "source=%%~fF"
    echo "!source:\=/!"
))
javac --release 17 -encoding UTF-8 -cp "lib\*" -d "bin" @bin\sources.txt
if errorlevel 1 exit /b 1
echo Da bien dich vao bin\.
exit /b 0
