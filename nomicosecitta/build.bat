@echo off
rem Compiles the server and the client into out\
setlocal enabledelayedexpansion

where javac >nul 2>&1
if errorlevel 1 (
  echo javac not found. Install JDK 17 or 21 and add its bin folder to PATH.
  exit /b 1
)

if not exist lib\javafx-controls-*.jar (
  echo The lib folder has no JavaFX jars.
  exit /b 1
)

if not exist out mkdir out

set FILES=
for /r src %%F in (*.java) do set FILES=!FILES! "%%F"

javac --module-path lib --add-modules javafx.controls,javafx.fxml -d out !FILES!
if errorlevel 1 (
  echo Build failed.
  exit /b 1
)
echo Compiled to out\
echo Start the server with:  run-server.bat
echo Start a client with:    run-client.bat
