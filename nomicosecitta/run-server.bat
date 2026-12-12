@echo off
rem Starts the server. It needs no graphics, so no JavaFX flags.
setlocal
java -cp out Server
if errorlevel 1 (
  echo.
  echo The server did not start. Did you run build.bat first?
  pause
)
