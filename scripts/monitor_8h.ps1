param(
    [int]$DurationHours = 8,
    [int]$IntervalMinutes = 60,
    [string]$ProjectRoot = ""
)

if ([string]::IsNullOrWhiteSpace($ProjectRoot)) {
    $ProjectRoot = Split-Path -Parent $PSScriptRoot
}

$ErrorActionPreference = "Continue"
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

$logFile = Join-Path $ProjectRoot "scripts\monitor_8h.log"
$heartbeatFile = Join-Path $ProjectRoot "scripts\monitor_heartbeat.json"
$startTime = Get-Date
$endTime = $startTime.AddHours($DurationHours)
$totalChecks = [Math]::Max(1, [int](($DurationHours * 60) / $IntervalMinutes) + 1)

function Write-MonitorLog([string]$Level, [string]$Message) {
    $ts = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
    $line = "[$ts] [$Level] $Message"
    Add-Content -Path $logFile -Value $line -Encoding UTF8
    Write-Output $line
}

Write-MonitorLog "INFO" "=== 8-Hour XiaoLiuRen & YuXiaJi Continuous Monitor Started ==="
Write-MonitorLog "INFO" "ProjectRoot=$ProjectRoot | Start=$($startTime.ToString('s')) | End=$($endTime.ToString('s')) | Interval=${IntervalMinutes}m"

$lastCommitSha = ""
$checkIndex = 0

while ((Get-Date) -le $endTime) {
    $checkIndex++
    Set-Location $ProjectRoot

    $commitSha = (git rev-parse --short HEAD 2>$null)
    $commitSubject = (git log -1 --pretty=%s 2>$null)
    $dirtyCount = @(git status --porcelain 2>$null).Count

    $apkPath = Join-Path $ProjectRoot "app\build\outputs\apk\debug\app-debug.apk"
    $apkExists = Test-Path $apkPath
    $apkInfo = if ($apkExists) {
        $f = Get-Item $apkPath
        "$([Math]::Round($f.Length / 1MB, 2))MB @ $($f.LastWriteTime.ToString('HH:mm:ss'))"
    } else {
        "MISSING"
    }

    $taliCount = if (Test-Path "$ProjectRoot\app\src\main\assets\talismans") {
        @(Get-ChildItem "$ProjectRoot\app\src\main\assets\talismans" -Filter "*.webp").Count
    } else { 0 }

    $pageCount = if (Test-Path "$ProjectRoot\app\src\main\assets\yuxiaji_pages") {
        @(Get-ChildItem "$ProjectRoot\app\src\main\assets\yuxiaji_pages" -Filter "*.webp").Count
    } else { 0 }

    $dataFiles = if (Test-Path "$ProjectRoot\app\src\main\assets\data") {
        @(Get-ChildItem "$ProjectRoot\app\src\main\assets\data" -Filter "*.json").Count
    } else { 0 }

    # Run JUnitCore test check if compiled classes exist
    $testStatus = "SKIPPED(not compiled yet)"
    $mainClasses = Join-Path $ProjectRoot "app\build\tmp\kotlin-classes\debug"
    $testClasses = Join-Path $ProjectRoot "app\build\tmp\kotlin-classes\debugUnitTest"
    if ((Test-Path $mainClasses) -and (Test-Path $testClasses)) {
        $java = "$env:JAVA_HOME\bin\java.exe"
        $cache = "$env:USERPROFILE\.gradle\caches\modules-2\files-2.1"
        $junit = (Get-ChildItem "$cache\junit\junit\4.13.2" -Recurse -Filter "junit-4.13.2.jar" -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
        $hamcrest = (Get-ChildItem "$cache\org.hamcrest\hamcrest-core" -Recurse -Filter "hamcrest-core-*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
        $kotlinStd = (Get-ChildItem "$cache\org.jetbrains.kotlin\kotlin-stdlib\2.0.21" -Recurse -Filter "kotlin-stdlib-2.0.21.jar" -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
        $serCore = (Get-ChildItem "$cache\org.jetbrains.kotlinx\kotlinx-serialization-core-jvm\1.7.3" -Recurse -Filter "*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
        $serJson = (Get-ChildItem "$cache\org.jetbrains.kotlinx\kotlinx-serialization-json-jvm\1.7.3" -Recurse -Filter "*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1).FullName
        if ($junit -and $kotlinStd) {
            $cp = @($mainClasses, $testClasses, $junit, $hamcrest, $kotlinStd, $serCore, $serJson) -join ';'
            $tOut = & $java "-Dfile.encoding=UTF-8" -cp $cp org.junit.runner.JUnitCore com.xiaoliuren.app.core.XiaoLiuRenCalculatorTest 2>&1
            $testStatus = if ($LASTEXITCODE -eq 0) { "PASS" } else { "FAIL: $(($tOut | Select-Object -Last 2) -join ' ')" }
        }
    }

    $stalled = ($checkIndex -gt 1 -and $commitSha -eq $lastCommitSha -and $dirtyCount -eq 0)
    $level = if ($testStatus -like "FAIL*") { "ERROR" } elseif ($stalled) { "WARN_STALLED" } else { "OK" }

    Write-MonitorLog $level "Check #$checkIndex/$totalChecks | HEAD=$commitSha ($commitSubject) | Dirty=$dirtyCount | APK=$apkInfo | Assets(talis=$taliCount, pages=$pageCount, json=$dataFiles) | Tests=$testStatus"

    $heartbeat = @{
        checkIndex = $checkIndex
        totalChecks = $totalChecks
        timestamp = (Get-Date).ToString("o")
        endsAt = $endTime.ToString("o")
        remainingMinutes = [Math]::Max(0, [int](($endTime - (Get-Date)).TotalMinutes))
        gitHead = $commitSha
        gitSubject = $commitSubject
        dirtyFiles = $dirtyCount
        apkStatus = $apkInfo
        talismansCount = $taliCount
        bookPagesCount = $pageCount
        dataJsonCount = $dataFiles
        testStatus = $testStatus
        stalled = $stalled
        pid = $PID
    } | ConvertTo-Json -Depth 3
    [System.IO.File]::WriteAllText($heartbeatFile, $heartbeat, (New-Object System.Text.UTF8Encoding($false)))

    $lastCommitSha = $commitSha
    if ((Get-Date).AddMinutes($IntervalMinutes) -gt $endTime) {
        break
    }
    Start-Sleep -Seconds ($IntervalMinutes * 60)
}

Write-MonitorLog "INFO" "=== 8-Hour Monitor Completed Normally ==="
