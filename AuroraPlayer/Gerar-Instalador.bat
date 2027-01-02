@echo off
rem Dois cliques neste arquivo geram o instalador em Instalador\AuroraPlayer-Setup.exe
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0packaging\windows\build-installer.ps1"
echo.
pause
