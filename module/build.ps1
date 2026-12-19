# Builds TikTokRootGuard.apk (LSPosed / Vector legacy Xposed module).
#
# Requirements:
#   - JDK 17+ (JAVA_HOME)                    javac, keytool
#   - Android SDK (ANDROID_HOME)             platforms/android-35/android.jar
#                                            build-tools/35.0.0 (aapt2, d8, zipalign, apksigner)
#   - Python 3 on PATH                       add_dex.py
#
# Usage (PowerShell):
#   $env:JAVA_HOME = 'C:\path\to\jdk-21'
#   $env:ANDROID_HOME = 'C:\path\to\android-sdk'
#   powershell -ExecutionPolicy Bypass -File module\build.ps1
#
# Output: module\TikTokRootGuard.apk
# Signing key: module\keystore.jks (auto-generated on first run, alias tiktokrootguard,
#              store/key password "android"). Do not commit it; publish your own builds.

$ErrorActionPreference = 'Stop'

$mod  = $PSScriptRoot
$root = Split-Path $mod -Parent

function Find-Jdk {
    if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) { return $env:JAVA_HOME }
    foreach ($candidate in @('jdk', 'jdk21', 'jdk17') | ForEach-Object { Join-Path $root $_ }) {
        if (Test-Path $candidate) {
            $sub = Get-ChildItem $candidate -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($sub -and (Test-Path (Join-Path $sub.FullName 'bin\javac.exe'))) { return $sub.FullName }
            if (Test-Path (Join-Path $candidate 'bin\javac.exe')) { return $candidate }
        }
    }
    throw 'JDK not found. Set JAVA_HOME to a JDK 17+ installation.'
}

function Find-Sdk {
    if ($env:ANDROID_HOME -and (Test-Path $env:ANDROID_HOME)) { return $env:ANDROID_HOME }
    if ($env:ANDROID_SDK_ROOT -and (Test-Path $env:ANDROID_SDK_ROOT)) { return $env:ANDROID_SDK_ROOT }
    foreach ($candidate in @('android-sdk', 'sdk') | ForEach-Object { Join-Path $root $_ }) {
        if (Test-Path $candidate) { return $candidate }
    }
    throw 'Android SDK not found. Set ANDROID_HOME to an SDK with platform android-35 and build-tools 35.0.0.'
}

$jdkDir = Find-Jdk
$jdkBin = Join-Path $jdkDir 'bin'
$sdk    = Find-Sdk

function Pick-BuildTools([string]$sdk) {
    $preferred = Join-Path $sdk 'build-tools\35.0.0'
    if (Test-Path (Join-Path $preferred 'aapt2.exe')) { return $preferred }
    $bt = Get-ChildItem (Join-Path $sdk 'build-tools') -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1
    if ($bt -and (Test-Path (Join-Path $bt.FullName 'aapt2.exe'))) { return $bt.FullName }
    throw 'Android build-tools not found (need aapt2, d8, zipalign, apksigner).'
}

function Pick-PlatformJar([string]$sdk) {
    foreach ($api in 35, 34, 36) {
        $jar = Join-Path $sdk "platforms\android-$api\android.jar"
        if (Test-Path $jar) { return $jar }
    }
    $plat = Get-ChildItem (Join-Path $sdk 'platforms') -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1
    if ($plat -and (Test-Path (Join-Path $plat.FullName 'android.jar'))) { return (Join-Path $plat.FullName 'android.jar') }
    throw 'Android platform android.jar not found (install platforms;android-35).'
}

$bt         = Pick-BuildTools $sdk
$androidJar = Pick-PlatformJar $sdk
$env:JAVA_HOME = $jdkDir

Set-Location $mod
Remove-Item -Recurse -Force build -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force build\gen, build\classes, build\dex | Out-Null

& "$bt\aapt2.exe" compile --dir res -o build\res.zip
if ($LASTEXITCODE -ne 0) { throw 'aapt2 compile failed' }

& "$bt\aapt2.exe" link -o build\base.apk -I $androidJar --manifest AndroidManifest.xml -R build\res.zip -A assets --java build\gen --auto-add-overlay --min-sdk-version 26 --target-sdk-version 35
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link failed' }

$javaFiles = @()
$javaFiles += (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$javaFiles += (Get-ChildItem build\gen -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& "$jdkBin\javac.exe" -source 8 -target 8 -Xlint:-options -encoding UTF-8 -bootclasspath $androidJar -classpath "$androidJar;$mod\libs\api-82.jar" -d build\classes $javaFiles
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

$classFiles = (Get-ChildItem build\classes -Recurse -Filter *.class | ForEach-Object { $_.FullName })
& "$bt\d8.bat" --release --lib $androidJar --min-api 26 --output build\dex $classFiles
if ($LASTEXITCODE -ne 0) { throw 'd8 failed' }

$py = Get-Command python -ErrorAction SilentlyContinue
if (-not $py) { $py = Get-Command py -ErrorAction SilentlyContinue }
if (-not $py) { throw 'Python 3 not found on PATH (needed for add_dex.py)' }
& $py.Source add_dex.py build\base.apk build\dex\classes.dex build\unsigned.apk
if ($LASTEXITCODE -ne 0) { throw 'add_dex failed' }

& "$bt\zipalign.exe" -f 4 build\unsigned.apk build\aligned.apk
if ($LASTEXITCODE -ne 0) { throw 'zipalign failed' }

if (-not (Test-Path "$mod\keystore.jks")) {
    & "$jdkBin\keytool.exe" -genkeypair -keystore "$mod\keystore.jks" -storepass android -keypass android -alias tiktokrootguard -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=TikTok Root Guard,O=tiktokmod,C=US"
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed' }
}

& "$bt\apksigner.bat" sign --ks "$mod\keystore.jks" --ks-pass pass:android --key-pass pass:android --ks-key-alias tiktokrootguard --out "$mod\TikTokRootGuard.apk" build\aligned.apk
if ($LASTEXITCODE -ne 0) { throw 'apksigner sign failed' }

& "$bt\apksigner.bat" verify --print-certs "$mod\TikTokRootGuard.apk"
if ($LASTEXITCODE -ne 0) { throw 'apksigner verify failed' }
Get-Item "$mod\TikTokRootGuard.apk" | Select-Object FullName, Length
