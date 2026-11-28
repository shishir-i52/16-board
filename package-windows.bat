@echo off
REM Builds 16 BOARD as a standalone Windows app (bundled Java runtime, no Java needed on the target PC).
REM Requirements: JDK 21 on PATH, Maven on PATH.
REM For the installer (.exe) you also need the WiX Toolset 3.x (https://wixtoolset.org) on PATH.

call mvn clean package || exit /b 1
copy /Y target\16-board.jar target\libs\ || exit /b 1

REM 1) Portable app folder: dist\16 BOARD\16 BOARD.exe  (no WiX needed)
jpackage --type app-image --name "16 BOARD" --app-version 1.0.0 ^
  --input target\libs --main-jar 16-board.jar --main-class com.sixteenboard.Main ^
  --dest dist || exit /b 1

REM 2) Installer: dist\16 BOARD-1.0.0.exe  (needs WiX)
jpackage --type exe --name "16 BOARD" --app-version 1.0.0 ^
  --input target\libs --main-jar 16-board.jar --main-class com.sixteenboard.Main ^
  --win-menu --win-shortcut --win-dir-chooser ^
  --dest dist

echo Done. See the dist folder.
