param([string]$SdkZip = 'cloudflare-site/dist/downloads/PolarisUI-SDK-2.4.5.zip')
$ErrorActionPreference='Stop'
$sdkRoot=Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $sdkRoot
Add-Type -AssemblyName System.IO.Compression
$licenseId='MIT'
$license=[IO.File]::ReadAllText((Join-Path $sdkRoot 'LICENSE'))
if (!$license.StartsWith('MIT License') -or !$license.Contains('Permission is hereby granted')) { throw 'MIT license not found at root' }
if (!([IO.File]::ReadAllText((Join-Path $sdkRoot 'licenses/PolarisUI-NC-FullSource-1.0-legacy.txt'))).Contains('LicenseRef-PolarisUI-NC-FullSource-1.0')) { throw 'Archived prior license is incomplete' }
function Read-ZipText($archive,[string]$name) {
    $entry=$archive.GetEntry($name)
    if (!$entry) { throw "Missing license entry: $name" }
    $reader=[IO.StreamReader]::new($entry.Open(),[Text.Encoding]::UTF8)
    try { return $reader.ReadToEnd() } finally { $reader.Dispose() }
}
$noticeFiles=@('LICENSE','THIRD-PARTY-NOTICES.md','licenses/MIT-legacy.txt','licenses/PolarisUI-NC-FullSource-1.0-legacy.txt')
$jars=@(Get-ChildItem -LiteralPath jdk8,jdk21 -Recurse -File -Filter '*.jar')
if ($jars.Count -ne 8) { throw 'Expected 8 release JARs' }
foreach ($jar in $jars) {
    $archive=[IO.Compression.ZipFile]::OpenRead($jar.FullName)
    try {
        foreach ($name in $noticeFiles) {
            if ((Read-ZipText $archive "META-INF/$name") -cne [IO.File]::ReadAllText((Join-Path $sdkRoot $name))) { throw "Stale notice in $($jar.Name): $name" }
        }
        if ($jar.Name -notlike '*-javadoc.jar') {
            if ((Read-ZipText $archive 'META-INF/MANIFEST.MF') -notmatch ('(?m)^PolarisUI-License: ' + [regex]::Escape($licenseId) + '\r?$')) { throw "Manifest license missing: $($jar.Name)" }
        }
    } finally { $archive.Dispose() }
}
[xml]$pom=Get-Content -LiteralPath pom.xml -Raw
if ($pom.project.licenses.license.name -ne 'MIT License') { throw 'Maven license mismatch' }
if (!(Get-Content -LiteralPath THIRD-PARTY-NOTICES.md -Raw).Contains('CC BY 4.0')) { throw 'Music license notice removed' }
if (!(Get-Content -LiteralPath licenses/MIT-legacy.txt -Raw).Contains('Copyright (c) 2026 LiquidGlass UI contributors')) { throw 'Historical copyright removed' }
$zip=[IO.Compression.ZipFile]::OpenRead([IO.Path]::GetFullPath($SdkZip))
try {
    foreach ($name in $noticeFiles) {
        if ((Read-ZipText $zip "PolarisUI-SDK-2.4.5/$name") -cne [IO.File]::ReadAllText((Join-Path $sdkRoot $name))) { throw "Stale SDK notice: $name" }
    }
    foreach ($jar in $jars) {
        $relative=[IO.Path]::GetRelativePath($sdkRoot,$jar.FullName).Replace('\','/')
        $entry=$zip.GetEntry("PolarisUI-SDK-2.4.5/$relative")
        if (!$entry) { throw "Missing SDK JAR: $relative" }
        $stream=$entry.Open();$hash=[Security.Cryptography.SHA256]::Create()
        try { $digest=[Convert]::ToHexString($hash.ComputeHash($stream)) } finally { $hash.Dispose();$stream.Dispose() }
        if ($digest -ne (Get-FileHash -LiteralPath $jar.FullName -Algorithm SHA256).Hash) { throw "Stale SDK JAR: $relative" }
    }
} finally { $zip.Dispose() }
Write-Output 'PASS: current license, third-party notices and historical MIT notice match all 8 JARs and the SDK ZIP; Maven metadata and retained music license verified.'
