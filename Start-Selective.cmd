@echo off
setlocal
cd /d "%~dp0TrialTor"
if not exist VChanGuard.exe (
 "%WINDIR%\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /target:winexe /out:VChanGuard.exe Guard.cs
 if errorlevel 1 exit /b 1
)
if exist stop.guard del stop.guard
start "" VChanGuard.exe <NUL >NUL 2>&1
echo Menyiapkan Tor dan pemantau V-Chan...
powershell.exe -NoProfile -Command "for($i=0;$i -lt 90;$i++){Start-Sleep 1; try{$s=(Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 http://127.0.0.1:19051/status).Content;if($s -eq 'vchan:ready'){exit 0};if($s -eq 'vchan:conflict'){break}}catch{}};exit 1"
if errorlevel 1 (
 echo Periksa TrialTor\guard.log dan watch-tor.log
 exit /b 1
)
echo Tor siap. Pemantau aktif sampai Stop-Selective.cmd dijalankan.
