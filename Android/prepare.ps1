$ErrorActionPreference="Stop"
Set-Location "$PSScriptRoot/.."
New-Item -ItemType Directory -Force AndroidTools | Out-Null
Set-Location AndroidTools
New-Item -ItemType Directory -Force tor,localbroadcastmanager,work/lib,work/out,work/bin3 | Out-Null
function Get-VerifiedFile($name,$url,$sha){
    if(!(Test-Path $name)){Invoke-WebRequest -UseBasicParsing $url -OutFile $name}
    if((Get-FileHash $name).Hash -ne $sha){throw "SHA-256 gagal: $name"}
}
$google="https://dl.google.com/dl/android/maven2/androidx"
$tor="https://repo.maven.apache.org/maven2/info/guardianproject/tor-android/0.4.9.18.1/tor-android-0.4.9.18.1"
Get-VerifiedFile platform-35_r02.zip "https://dl.google.com/android/repository/platform-35_r02.zip" 0988CACAD01B38A18A47BAC14A0695F246BC76C1B06C0EEB8EB0DC825AB0C8E0
Get-VerifiedFile build-tools_r35_windows.zip "https://dl.google.com/android/repository/build-tools_r35_windows.zip" 5753C679A1B90BCF6FBC9945A2CE39DFB9E74F1DF0831A1E1866AE5B594326F0
Get-VerifiedFile localbroadcastmanager.aar "$google/localbroadcastmanager/localbroadcastmanager/1.1.0/localbroadcastmanager-1.1.0.aar" A22B94A77789F3B34BECD24082231300524011CCC83F026142C49AD60131379B
Get-VerifiedFile tor.aar "$tor.aar" 85083F2E4DCFFDDA46849B10CDA81CBFAF7E484FB0FAD3C23B91EE5F7C9AB061
Get-VerifiedFile annotation.jar "$google/annotation/annotation-jvm/1.8.1/annotation-jvm-1.8.1.jar" 9AAB326D9492800991854360AC248F493CE7F7C3183519309B78ACE9E240F6F6
Get-VerifiedFile tor-src.jar "$tor-sources.jar" B86165CA7C0736E069532F3457708BA80E511DCBDF4A8A473FD519A55DB50423
foreach($file in "platform-35_r02.zip","build-tools_r35_windows.zip"){tar.exe -xf $file; if($LASTEXITCODE){throw $file}}
tar.exe -xf tor.aar -C tor jni
tar.exe -xf tor-src.jar -C tor
tar.exe -xf localbroadcastmanager.aar -C localbroadcastmanager classes.jar
Copy-Item tor/jni/* work/lib -Recurse -Force
