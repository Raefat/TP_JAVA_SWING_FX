@echo off
echo Creating standalone Event Manager EXE...
echo.

set PROJECT_DIR=%~dp0

jpackage ^
  --type app-image ^
  --name "EventManager" ^
  --dest "%PROJECT_DIR%target\app-image" ^
  --input "%PROJECT_DIR%target" ^
  --main-jar EventManager-1.0-SNAPSHOT-all.jar ^
  --main-class com.evenementiel.MainApp ^
  --app-version 1.0.0 ^
  --vendor "Event Manager"

echo.
echo Done! Find the EXE at:
echo %PROJECT_DIR%target\app-image\EventManager.exe
echo.
pause