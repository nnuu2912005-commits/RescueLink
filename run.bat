@echo off
rem Compiles and starts RescueLink. It needs a JDK (17 or newer) in the PATH.
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java src\structures\*.java src\models\*.java src\services\*.java src\ui\*.java
if errorlevel 1 goto failed

if "%1"=="tests" (
    java -cp out ScenarioTests
) else (
    java -cp out Main
)
pause
exit /b

:failed
echo.
echo RescueLink could not be compiled. Check that a JDK is installed.
pause
exit /b 1
