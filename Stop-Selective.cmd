@echo off
cd /d "%~dp0TrialTor"
echo stop>stop.guard
powershell.exe -NoProfile -Command "$g=Get-Process VChanGuard -ErrorAction SilentlyContinue | Where-Object {$_.Path -eq (Join-Path $pwd 'VChanGuard.exe')};if($g){$g.WaitForExit(10000) | Out-Null};Get-Process -ErrorAction SilentlyContinue | Where-Object {$_.ProcessName -eq 'tor' -and $_.Path -eq (Join-Path $pwd 'tor\tor.exe')} | Stop-Process -ErrorAction Stop; exit 0"
