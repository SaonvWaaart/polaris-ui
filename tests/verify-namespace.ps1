param(
    [string]$ReadObject = 'llvm-readobj',
    [string]$BaselineSdk = '',
    [switch]$NativeSmoke
)
$ErrorActionPreference = 'Stop'
$sdkRoot = Split-Path -Parent $PSScriptRoot
Set-Location -LiteralPath $sdkRoot
Add-Type -AssemblyName System.IO.Compression
$jdkSettings=(& java -XshowSettings:properties -version 2>&1) -join "`n"
$jdkRoot=[regex]::Match($jdkSettings,'(?m)^\s*java.home = (.+)$').Groups[1].Value.Trim()
$javap=Join-Path $jdkRoot $(if($IsWindows){'bin/javap.exe'}else{'bin/javap'})
if (!(Test-Path -LiteralPath $javap)) { throw 'A full JDK with javap is required' }
$resultDir = Join-Path $PSScriptRoot 'results/package-migration'
New-Item -ItemType Directory -Path $resultDir -Force | Out-Null
$tests = @('LogicTest','MaterialPresetTest','QualityLogicTest','MaterialSettingsTest','EdgeOpticsSettingsTest','ClipSpacingTest','SceneExamplesTest','StepperTest','MotionTest','NeutralInteractionTest','SdfAtlasTest')
$sources = $tests | ForEach-Object { "tests/$_.java" }
$report = [ordered]@{package='polaris.sdk.ui';runtime=(& java -version 2>&1 | Out-String).Trim();targets=@();windowsNativeRuntimeTested=$false;linuxNativeRuntimeTested=$false}
$api = @{}
$publicClasses = @(Get-ChildItem src/main/java/polaris/sdk/ui -Recurse -File -Filter '*.java' | Where-Object {
    $_.FullName -notmatch '[\\/]demo[\\/]' -and [IO.File]::ReadAllText($_.FullName) -match '(?m)^public\s+(?:(?:final|abstract)\s+)?(?:class|interface|enum)'
} | ForEach-Object { ([IO.Path]::GetRelativePath((Join-Path $sdkRoot 'src/main/java'),$_.FullName) -replace '\.java$','').Replace('\','.').Replace('/','.') } | Sort-Object)
$hashes = @()
foreach ($target in @(8,21)) {
    $output = "build/package-check-jdk$target"
    New-Item -ItemType Directory -Path $output -Force | Out-Null
    $library = "jdk$target/lib/liquidglass-ui-jdk$target.jar"
    $demo = "jdk$target/demo/liquidglass-ui-demo-jdk$target.jar"
    & javac --release $target -encoding UTF-8 -Xlint:-options -cp $demo -d $output @sources
    if ($LASTEXITCODE -ne 0) { throw "Test compilation failed: $target" }
    $assertions = 0
    foreach ($test in $tests) {
        $main = if ($test -eq 'SdfAtlasTest') { 'polaris.sdk.ui.render.SdfAtlasTest' } else { $test }
        $log = & java '-Djava.awt.headless=true' -cp "$demo$([IO.Path]::PathSeparator)$output" $main 2>&1
        $exitCode = $LASTEXITCODE
        $log | Set-Content -LiteralPath (Join-Path $resultDir "jdk$target-$test.log") -Encoding utf8
        if ($exitCode -ne 0) { throw "Test failed: Java $target $test`n$log" }
        $totals = [regex]::Matches(($log -join "`n"),'(?m)^TOTAL (\d+) ')
        if ($totals.Count -eq 0) { throw "No assertion summary: $test" }
        foreach ($total in $totals) { $assertions += [int]$total.Groups[1].Value }
    }
    if ($NativeSmoke) {
        & javac --release $target -encoding UTF-8 -Xlint:-options -cp $library -d $output tests/NamespaceNativeSmoke.java
        if ($LASTEXITCODE -ne 0) { throw 'Native smoke compilation failed' }
        $nativeLog=& java --enable-native-access=ALL-UNNAMED -cp "$library$([IO.Path]::PathSeparator)$output" NamespaceNativeSmoke 2>&1
        $nativeExit=$LASTEXITCODE
        $nativeLog | Set-Content -LiteralPath (Join-Path $resultDir "jdk$target-native.log") -Encoding utf8
        if ($nativeExit -ne 0) { throw "Native smoke failed: $nativeLog" }
        if ($IsWindows) { $report.windowsNativeRuntimeTested=$true }
        if ($IsLinux) { $report.linuxNativeRuntimeTested=$true }
        Write-Output $nativeLog
    }
    $jars = @(Get-ChildItem -LiteralPath "jdk$target" -Recurse -Filter '*.jar')
    if ($jars.Count -ne 4) { throw 'Expected library, demo, source and Javadoc JARs' }
    foreach ($jar in $jars) {
        $archive = [IO.Compression.ZipFile]::OpenRead($jar.FullName)
        try {
            foreach ($entry in $archive.Entries) {
                if ($entry.FullName -match 'dev/liquidglass|polaris/sdk/ui/ui/') { throw "Invalid namespace in $($jar.Name): $($entry.FullName)" }
                if ($entry.FullName.EndsWith('.class')) {
                    $stream=$entry.Open(); $reader=[IO.BinaryReader]::new($stream)
                    try { $header=$reader.ReadBytes(8) } finally { $reader.Dispose(); $stream.Dispose() }
                    $major=256*[int]$header[6]+[int]$header[7]
                    if ($major -ne (44+$target)) { throw "Class target mismatch: $major" }
                }
            }
            if ($jar.FullName -eq (Get-Item $library).FullName) {
                foreach ($control in (Get-Content docs/controls.json -Raw | ConvertFrom-Json)) {
                    if (!$archive.GetEntry($control.class.Replace('.','/')+'.class')) { throw "Missing control: $($control.class)" }
                }
                if (@($archive.Entries | Where-Object {$_.FullName.StartsWith('polaris/sdk/ui/demo/')}).Count) { throw 'Demo leaked into library' }
            }
            if ($jar.FullName -eq (Get-Item $demo).FullName) {
                $reader=[IO.StreamReader]::new($archive.GetEntry('META-INF/MANIFEST.MF').Open())
                try { if ($reader.ReadToEnd() -notmatch 'Main-Class: polaris.sdk.ui.demo.Main') { throw 'Incorrect demo main class' } } finally { $reader.Dispose() }
            }
        } finally { $archive.Dispose() }
        $relative=[IO.Path]::GetRelativePath($sdkRoot,$jar.FullName).Replace('\','/')
        $hashes += (Get-FileHash -LiteralPath $jar.FullName -Algorithm SHA256).Hash.ToLowerInvariant()+'  '+$relative
    }
    $api[$target] = (& $javap -public -classpath $library @publicClasses) -join "`n"
    if ($LASTEXITCODE -ne 0) { throw 'javap failed' }
    if ($BaselineSdk) {
        $oldJar=Join-Path $sdkRoot "build/package-check-jdk$target/before.jar"
        $zip=[IO.Compression.ZipFile]::OpenRead($BaselineSdk)
        try {
            $entry=$zip.GetEntry("PolarisUI-SDK-2.4.5/$library")
            if (!$entry) { throw 'Baseline library missing' }
            [IO.Compression.ZipFileExtensions]::ExtractToFile($entry,$oldJar,$true)
        } finally { $zip.Dispose() }
        $oldClasses=$publicClasses | ForEach-Object { $_.Replace('polaris.sdk.ui.samples','dev.liquidglass.samples').Replace('polaris.sdk.ui','dev.liquidglass.ui') }
        $before=(& $javap -public -classpath $oldJar @oldClasses) -join "`n"
        if ($LASTEXITCODE -ne 0) { throw 'Baseline javap failed' }
        $mapped=$before.Replace('dev.liquidglass.ui','polaris.sdk.ui').Replace('dev.liquidglass.samples','polaris.sdk.ui.samples')
        if ($mapped -cne $api[$target]) { throw "Public API changed beyond package names: $target" }
    }
    $report.targets += [ordered]@{javaTarget=$target;tests=$tests.Count;assertions=$assertions;publicClasses=$publicClasses.Count;baselineApiMatches=[bool]$BaselineSdk}
    Write-Output "PASS Java $target target: $assertions assertions, $($publicClasses.Count) public classes, 4 JARs"
}
if ($api[8] -cne $api[21]) { throw 'Public APIs differ between Java targets' }
$expected=@([regex]::Matches((Get-Content src/main/java/polaris/sdk/ui/render/NativeGpu.java -Raw),'static native \S+ (\w+)\s*\(') | ForEach-Object {$_.Groups[1].Value} | Sort-Object)
foreach ($platform in @('windows','linux')) {
    $binary=if($platform -eq 'windows'){'resources/natives/windows-x64/liquidglass-ui.dll'}else{'resources/natives/linux-x64/libliquidglass-ui.so'}
    $flag=if($platform -eq 'windows'){'--coff-exports'}else{'--dyn-symbols'}
    $symbols=(& $ReadObject $flag $binary) -join "`n"
    if ($LASTEXITCODE -ne 0) { throw 'Native export inspection failed' }
    if ($symbols -match 'Java_dev_liquidglass') { throw 'Old JNI export remains' }
    $actual=@([regex]::Matches($symbols,'Java_polaris_sdk_ui_render_NativeGpu_(\w+)') | ForEach-Object {$_.Groups[1].Value} | Sort-Object -Unique)
    if (($actual -join ',') -cne ($expected -join ',')) { throw "JNI mismatch: $platform" }
    $report["${platform}JniExports"]=$actual.Count
    Write-Output "PASS $platform JNI exports: $($actual.Count)"
}
if (!(Test-Path docs/javadoc/polaris/sdk/ui/DesktopWindow.html) -or (Test-Path docs/javadoc/dev)) { throw 'Javadoc namespace mismatch' }
$hashes | Sort-Object | Set-Content -LiteralPath SHA256SUMS.txt -Encoding utf8
$report | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $resultDir 'verification.json') -Encoding utf8
Write-Output 'PASS namespace migration; logic tests run on the recorded local JVM, not separate Java 8 / 21 runtimes.'
