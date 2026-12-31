@echo off
rem Change these two paths if Java or JavaFX is installed in another folder.
set "JDK=C:\Program Files\Apache NetBeans\jdk"
set "FX=C:\Program Files\Java\javafx-sdk-26.0.2\lib"

cd /d "%~dp0"
if not exist out mkdir out
"%JDK%\bin\javac.exe" --module-path "%FX%" --add-modules javafx.controls -d out src\*.java src\structures\*.java src\models\*.java src\services\*.java src\ui\*.java
if errorlevel 1 goto failed
copy /y src\ui\style.css out\ui\ >nul

if "%1"=="tests" (
    "%JDK%\bin\java.exe" -cp out ScenarioTests
    exit /b
)
"%JDK%\bin\java.exe" --enable-native-access=javafx.graphics --module-path "%FX%" --add-modules javafx.controls -cp out Main
if errorlevel 1 goto failed
exit /b

:failed
echo.
echo RescueLink could not start. Check the two paths at the top of run.bat.
pause
exit /b 1
