@echo off
cd /d "%~dp0TrialTor"
powershell.exe -NoProfile -Command "Get-Process tor -ErrorAction SilentlyContinue | Where-Object {$_.Path -eq (Join-Path $pwd 'tor\tor.exe')} | Stop-Process"
