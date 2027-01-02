@echo off
rem Dois cliques geram relatorio-armazenamento.txt. Nada e apagado.
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0packaging\windows\measure-storage.ps1"
echo.
pause
