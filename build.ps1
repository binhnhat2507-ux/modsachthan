$ErrorActionPreference = 'Stop'

$javaExe = 'java'
if ($env:JAVA_HOME) {
    $javaHomeExe = Join-Path $env:JAVA_HOME 'bin\java.exe'
    if (Test-Path $javaHomeExe) {
        $javaExe = $javaHomeExe
    }
}
# java prints to stderr, which Windows PowerShell 5.1 treats as fatal under 'Stop'.
$ErrorActionPreference = 'Continue'
$javaOutput = (& $javaExe -XshowSettings:properties -version 2>&1 | Out-String)
$javaMatch = [regex]::Match($javaOutput, 'java\.specification\.version\s*=\s*(\d+)')
if (-not $javaMatch.Success) {
    $javaOutput = (& $javaExe -version 2>&1 | Out-String)
    $javaMatch = [regex]::Match($javaOutput, 'version\s+"?(\d+)')
}
$ErrorActionPreference = 'Stop'
if (-not $javaMatch.Success) {
    throw 'Không đọc được phiên bản Java. Hãy cài JDK 25 và cấu hình PATH/JAVA_HOME.'
}
$javaMajor = [int]$javaMatch.Groups[1].Value
if ($javaMajor -lt 25) {
    throw "Mod Minecraft 26.2 cần Java 25 trở lên. Máy hiện tại đang dùng Java $javaMajor. Hãy cài JDK 25 rồi chạy lại build.bat."
}

$gradleVersion = '9.9.4'
$toolsDir = Join-Path $PSScriptRoot '.tools'
$gradleHome = Join-Path $toolsDir "gradle-$gradleVersion"
$gradleExe = Join-Path $gradleHome 'bin\gradle.bat'

New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null
if (-not (Test-Path $gradleExe)) {
    $zipPath = Join-Path $toolsDir "gradle-$gradleVersion-bin.zip"
    $url = "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip"
    Write-Host "Đang tải Gradle $gradleVersion từ máy chủ chính thức..."
    Invoke-WebRequest -Uri $url -OutFile $zipPath
    $checksumUrl = "$url.sha256"
    $checksumPath = "$zipPath.sha256"
    Invoke-WebRequest -Uri $checksumUrl -OutFile $checksumPath
    $expectedSha256 = ((Get-Content $checksumPath -Raw).Trim() -split '\s+')[0].ToLowerInvariant()
    $actualSha256 = (Get-FileHash -Path $zipPath -Algorithm SHA256).Hash.ToLowerInvariant()
    Remove-Item $checksumPath -Force
    if ($actualSha256 -ne $expectedSha256) {
        Remove-Item $zipPath -Force
        throw 'Checksum SHA-256 của Gradle không khớp. Đã dừng để bảo vệ máy tính.'
    }
    Expand-Archive -Path $zipPath -DestinationPath $toolsDir -Force
    Remove-Item $zipPath -Force
}

Write-Host 'Đang biên dịch Omni Book cho Minecraft 26.2...'
Push-Location $PSScriptRoot
try {
    & $gradleExe build --no-daemon
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build thất bại với mã lỗi $LASTEXITCODE. Hãy đọc log phía trên."
    }
    Write-Host ''
    Write-Host 'BUILD THÀNH CÔNG.' -ForegroundColor Green
    $modVersion = ((Get-Content 'gradle.properties') -match '^mod_version=')[0] -replace '^mod_version=', ''
    Write-Host "File mod nằm trong: $PSScriptRoot\build\libs\omni-book-$modVersion.jar"
}
finally {
    Pop-Location
}
