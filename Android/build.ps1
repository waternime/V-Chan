$ErrorActionPreference="Stop"
Set-Location "$PSScriptRoot\..\AndroidTools"
$jdk=$env:JAVA_HOME
if(!(Test-Path "$jdk/bin/javac.exe")){throw "Set JAVA_HOME ke JDK 17"}
$bt="$pwd\android-15"
$lib="$pwd\android-35\android.jar"
$deps=@("annotation.jar","localbroadcastmanager/classes.jar")
function Invoke-BuildTool($program) {
    & $program @args
    if($LASTEXITCODE){throw "$program failed"}
}
Invoke-BuildTool "$jdk/bin/javac.exe" -encoding UTF-8 -source 17 -target 17 "-Xlint:none" -classpath "$lib;$($deps -join ';')" -d work/bin3 ../Android/Search.java ../Android/Tunnel.java ../Android/Relay.java (Get-ChildItem tor -Recurse -Filter *.java).FullName
Invoke-BuildTool "$jdk/bin/jar.exe" cf work/search.jar -C work/bin3 .
Invoke-BuildTool "$jdk/bin/java.exe" -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --min-api 29 --lib $lib --output work/out work/search.jar @deps
Invoke-BuildTool "$bt/aapt.exe" package -f -M ../Android/AndroidManifest.xml -S ../Android/res -I $lib -F work/base.apk
Set-Location work
Copy-Item out/classes.dex . -Force
Invoke-BuildTool "$jdk/bin/jar.exe" uf base.apk classes.dex lib
Invoke-BuildTool "$bt/zipalign.exe" -f 4 base.apk aligned.apk
if(!(Test-Path signing.p12)){
    [IO.File]::WriteAllText("$pwd/key.pass",[guid]::NewGuid().ToString())
    Invoke-BuildTool "$jdk/bin/keytool.exe" -genkeypair -alias vchan -keystore signing.p12 "-storepass:file" key.pass -keyalg RSA -keysize 3072 -validity 9000 -dname "CN=V-Chan Local"
}
Invoke-BuildTool "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" sign --ks signing.p12 --ks-pass file:key.pass --out ../../V-Chan.apk aligned.apk
Invoke-BuildTool "$jdk/bin/java.exe" -jar "$bt/lib/apksigner.jar" verify --verbose ../../V-Chan.apk
