@echo off
chcp 65001 >nul
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1"
if errorlevel 1 (
  echo.
  echo BUILD THAT BAI. Hay doc thong bao loi phia tren.
  pause
  exit /b 1
)
echo.
pause
