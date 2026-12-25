param([switch]$APKOnly)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$jdk='C:\Program Files\Java\jdk-21\bin'
$sdk="$env:LOCALAPPDATA\Android\Sdk"
$b="$sdk\build-tools\36.0.0"
$jar="$sdk\platforms\android-36\android.jar"
$tools="$env:LOCALAPPDATA\HinglishReply\tools"
$bt="$tools\bundletool-all-1.18.3.jar"
if(!$APKOnly){
 if(!(Test-Path $bt)){
  New-Item -ItemType Directory -Force $tools | Out-Null
  Invoke-WebRequest https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar -OutFile $bt
 }
 if((Get-FileHash $bt).Hash -ne 'A099CFA1543F55593BC2ED16A70A7C67FE54B1747BB7301F37FDFD6D91028E29'){throw 'Unexpected bundletool digest'}
}
$work=(New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid()))).FullName
function Check-ToolExit { if ($LASTEXITCODE -ne 0) { throw "Build failed with code $LASTEXITCODE" } }
$store="$env:LOCALAPPDATA\Bolvi\signing"
New-Item -ItemType Directory -Force $store | Out-Null
$ks="$store\bolvi-release.p12"
$pw="$store\password.dpapi"
if(!(Test-Path $pw) -and !(Test-Path $ks)){
 $random=[System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32)
 $secure=ConvertTo-SecureString ([Convert]::ToBase64String($random)) -AsPlainText -Force
 ConvertFrom-SecureString $secure | Out-File -FilePath $pw -Encoding ascii -NoClobber
}
$env:BOLVI_PASS=[System.Net.NetworkCredential]::new('',(Get-Content $pw | ConvertTo-SecureString)).Password
try{
 if(!(Test-Path $ks)){
  if(Test-Path 'release/bolvi-public.pem'){throw 'Restore original keystore first.'}
  & "$jdk\keytool.exe" -genkeypair -storetype PKCS12 -keystore $ks -storepass:env BOLVI_PASS -alias bolvi -keyalg RSA -keysize 3072 -validity 12000 -dname "CN=Adarsh Paswan, O=Bolvi" -noprompt
  Check-ToolExit
 }
 & "$jdk\keytool.exe" -exportcert -rfc -alias bolvi -keystore $ks -storepass:env BOLVI_PASS -file "$work\public.pem"
 Check-ToolExit
 if((Test-Path release/bolvi-public.pem) -and ((Get-FileHash release/bolvi-public.pem).Hash -ne (Get-FileHash "$work\public.pem").Hash)){throw 'Different signing certificate'}
 Copy-Item "$work\public.pem" release/bolvi-public.pem
 & "$b\aapt2.exe" compile --dir app/res -o "$work\res.zip"
 Check-ToolExit
 & "$b\aapt2.exe" link -I $jar --java $work "$work\res.zip" --manifest app/AndroidManifest.xml -o "$work\base.apk"
 Check-ToolExit
 $src=(Get-ChildItem app -Filter *.java -File).FullName
 & "$jdk\javac.exe" -g:none -encoding UTF-8 --release 8 -Xlint:-options -classpath $jar -d $work $src "$work\com\adarshpaswan\bolvi\R.java"
 Check-ToolExit
 $classes=(Get-ChildItem $work -Filter *.class -Recurse).FullName
 & "$b\d8.bat" --release --min-api 28 --lib $jar --output $work $classes
 Check-ToolExit
 Push-Location $work
 try { & "$b\aapt.exe" add base.apk classes.dex; Check-ToolExit } finally { Pop-Location }
 & "$b\zipalign.exe" -f 4 "$work\base.apk" "$work\aligned.apk"
 Check-ToolExit
 & "$b\apksigner.bat" sign --ks $ks --ks-pass env:BOLVI_PASS --v4-signing-enabled false --out "$work\Bolvi.apk" "$work\aligned.apk"
 Check-ToolExit
 & "$b\apksigner.bat" verify --verbose --print-certs "$work\Bolvi.apk"
 Check-ToolExit
 & "$b\zipalign.exe" -c 4 "$work\Bolvi.apk"
 Check-ToolExit
 Copy-Item "$work\Bolvi.apk" release/Bolvi.apk -Force
 if(!$APKOnly){
  & "$b\aapt2.exe" link --proto-format -I $jar "$work\res.zip" --manifest app/AndroidManifest.xml -o "$work\resources.zip"
  Check-ToolExit
  Expand-Archive "$work\resources.zip" "$work\base"
  New-Item -ItemType Directory "$work\base\manifest","$work\base\dex" | Out-Null
  Move-Item -LiteralPath "$work\base\AndroidManifest.xml" -Destination "$work\base\manifest\AndroidManifest.xml"
  Copy-Item "$work\classes.dex" "$work\base\dex\classes.dex"
  & "$jdk\jar.exe" --create --file "$work\base.zip" --no-manifest -C "$work\base" .
  Check-ToolExit
  & "$jdk\java.exe" -cp $bt com.android.tools.build.bundletool.BundleToolMain build-bundle "--modules=$work\base.zip" "--output=$work\Bolvi.aab"
  Check-ToolExit
  & "$jdk\jarsigner.exe" -keystore $ks -storepass:env BOLVI_PASS "$work\Bolvi.aab" bolvi
  Check-ToolExit
  & "$jdk\jarsigner.exe" -verify "$work\Bolvi.aab"
  Check-ToolExit
  & "$jdk\java.exe" -cp $bt com.android.tools.build.bundletool.BundleToolMain validate "--bundle=$work\Bolvi.aab"
  Check-ToolExit
  Copy-Item "$work\Bolvi.aab" release/Bolvi.aab -Force
 }
} finally { Remove-Item Env:BOLVI_PASS -ErrorAction SilentlyContinue }

