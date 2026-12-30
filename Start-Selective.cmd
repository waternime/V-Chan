@echo off
setlocal
cd /d "%~dp0TrialTor"
echo Menyiapkan Tor untuk ekstensi V-Chan...
powershell.exe -NoProfile -Command "$p=Get-Process tor -ErrorAction SilentlyContinue | Where-Object {$_.Path -eq (Join-Path $pwd 'tor\tor.exe')}; if(!$p){$p=Start-Process .\tor\tor.exe -ArgumentList '-f trial.conf' -WindowStyle Hidden -PassThru -RedirectStandardOutput boot.log}; for($i=0;$i -lt 90;$i++){Start-Sleep 1; if($p.HasExited){exit 1}; if(Select-String -Quiet -Path boot.log -SimpleMatch 'Bootstrapped 100'){exit 0}};exit 1"
if errorlevel 1 (
 echo Koneksi gagal. Periksa TrialTor\boot.log
 pause
 exit /b 1
)
echo Tor siap. Aktifkan V-Chan dari toolbar Chrome.
