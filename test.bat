@echo off
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"
call "%~dp0build.bat"
if errorlevel 1 exit /b 1
if not exist "bin-test" mkdir "bin-test"
if errorlevel 1 exit /b 1
>"bin-test\sources.txt" (for /r "test" %%F in (*.java) do @(
    set "source=%%~fF"
    echo "!source:\=/!"
))
javac --release 17 -encoding UTF-8 -cp "bin;lib\*;lib\test\*" -d "bin-test" @bin-test\sources.txt
if errorlevel 1 exit /b 1
java --enable-native-access=ALL-UNNAMED -cp "bin;bin-test;lib\*;lib\test\*" vn.edu.domin.TestRunner
exit /b %errorlevel%
