@echo off
echo ========================================
echo Building Event Manager with jpackage
echo ========================================
echo.

set PROJECT_DIR=%~dp0
set JAR_NAME=EventManager-all.jar
set INSTALLER_DIR=%PROJECT_DIR%target\installer
set JAVAFX_PATH=%USERPROFILE%\.m2\repository\org\openjfx

REM Step 1: Build JAR
echo Step 1: Building JAR...
cd /d "%PROJECT_DIR%"
"C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" clean package

if not exist "%PROJECT_DIR%target\%JAR_NAME%" (
    echo ERROR: JAR not found!
    pause
    exit /b 1
)

REM Step 2: Create installer directory
echo Step 2: Creating installer directory...
if not exist "%INSTALLER_DIR%" mkdir "%INSTALLER_DIR%"

REM Step 3: Run jpackage
echo Step 3: Creating EXE installer with jpackage...
jpackage ^
  --type exe ^
  --name "EventManager" ^
  --dest "%INSTALLER_DIR%" ^
  --input "%PROJECT_DIR%target" ^
  --main-jar %JAR_NAME% ^
  --main-class com.evenementiel.MainApp ^
  --app-version 1.0.0 ^
  --vendor "Event Manager" ^
  --description "Event Manager Application" ^
  --copyright "2024 Event Manager" ^
  --win-dir-chooser ^
  --win-menu ^
  --win-menu-group "Event Manager" ^
  --win-shortcut ^
  --win-shortcut-prompt ^
  --module-path "%JAVAFX_PATH%\javafx-controls\17.0.2\javafx-controls-17.0.2.jar;%JAVAFX_PATH%\javafx-fxml\17.0.2\javafx-fxml-17.0.2.jar;%JAVAFX_PATH%\javafx-graphics\17.0.2\javafx-graphics-17.0.2.jar;%JAVAFX_PATH%\javafx-base\17.0.2\javafx-base-17.0.2.jar" ^
  --add-modules javafx.controls,javafx.fxml

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Installer creation failed!
    echo.
    echo Make sure you have Java 14+ installed and jpackage available.
    echo Check with: jpackage --version
    pause
    exit /b 1
)

echo.
echo ========================================
echo SUCCESS!
echo Installer: %INSTALLER_DIR%\EventManager-1.0.0.exe
echo ========================================
echo.
pause
