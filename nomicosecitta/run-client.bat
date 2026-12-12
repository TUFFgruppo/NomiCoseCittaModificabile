@echo off
rem Starts one client (the window).
setlocal
java --module-path lib --add-modules javafx.controls,javafx.fxml -cp out Main
if errorlevel 1 (
  echo.
  echo The client did not start. Did you run build.bat first?
  pause
)
