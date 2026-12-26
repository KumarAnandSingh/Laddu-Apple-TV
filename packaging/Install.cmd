@echo off
setlocal
cd /d "%~dp0"
set "PATH=%PATH%;%LOCALAPPDATA%\Android\Sdk\platform-tools"
powershell.exe -NoProfile -File "%~dp0install.ps1"
set "result=%ERRORLEVEL%"
pause
exit /b %result%
