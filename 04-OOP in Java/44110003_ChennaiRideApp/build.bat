
@echo off
setlocal
cd /d "%~dp0"

chcp 65001 > nul

if not exist out mkdir out

echo Compiling Java source files...

powershell -NoProfile -Command "$files = Get-ChildItem -Path src -Recurse -Filter *.java; javac -encoding UTF-8 --release 17 -d out $files.FullName; exit $LASTEXITCODE"

if errorlevel 1 goto failed

echo Compilation successful.
echo.

echo Running Chennai Ride App...
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.app.ChennaiRideApp
if errorlevel 1 goto failed

echo.
echo Running SelfCheck...
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.check.SelfCheck
if errorlevel 1 goto failed

echo.
echo Build completed successfully.
exit /b 0

:failed
echo Build or execution failed.
exit /b 1
