<#
.SYNOPSIS
    一条命令修改版本号，并（可选）直接推送到 main，触发自动打包发布。

.DESCRIPTION
    只改 app/build.gradle.kts 里的 versionName 与 versionCode 两行，其余内容与换行符原样保留。
    推送 main 后，.github/workflows/release.yml 会读取 versionName 得到 tag v<versionName>，
    若远端还没有该 tag，则自动编译、签名并发布 GitHub Release（APK + .sha256）。

.PARAMETER Version
    新的 versionName，例如 2.2.0 / 2.2.0-beta1（含 "-" 会被自动标记为预发布）。

.PARAMETER VersionCode
    指定 versionCode，默认在现有值上 +1。必须严格大于当前值，否则 Android 无法覆盖安装。

.PARAMETER Push
    改完后自动 git add / commit / push origin main。

.EXAMPLE
    ./scripts/bump-version.ps1 2.2.0
    ./scripts/bump-version.ps1 2.2.0 -Push
    ./scripts/bump-version.ps1 3.0.0 -VersionCode 30 -Push
#>
param(
    [Parameter(Mandatory = $true, Position = 0)]
    [string]$Version,

    [int]$VersionCode = 0,

    [switch]$Push
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot
if (-not $repoRoot) { $repoRoot = (Get-Location).Path }
$gradleFile = Join-Path $repoRoot 'app/build.gradle.kts'

if (-not (Test-Path $gradleFile)) {
    throw "找不到 $gradleFile，请在仓库根目录或 scripts/ 下运行。"
}

if ($Version -notmatch '^\d+\.\d+\.\d+([-.][0-9A-Za-z.-]+)?$') {
    throw "版本号格式应为 主.次.修订（如 2.2.0），可选后缀（如 2.2.0-beta1）。当前：$Version"
}

$utf8 = New-Object System.Text.UTF8Encoding($false)
$text = [System.IO.File]::ReadAllText($gradleFile, $utf8)

$nameMatch = [regex]::Match($text, 'versionName\s*=\s*"([^"]+)"')
$codeMatch = [regex]::Match($text, 'versionCode\s*=\s*(\d+)')
if (-not $nameMatch.Success -or -not $codeMatch.Success) {
    throw 'app/build.gradle.kts 中未找到 versionName / versionCode 赋值。'
}

$oldName = $nameMatch.Groups[1].Value
$oldCode = [int]$codeMatch.Groups[1].Value
$newCode = if ($VersionCode -gt 0) { $VersionCode } else { $oldCode + 1 }

if ($newCode -le $oldCode) {
    throw "versionCode 必须严格递增：当前 $oldCode，目标 $newCode。"
}
if ($Version -eq $oldName) {
    Write-Host "versionName 已经是 $Version，仅更新 versionCode。" -ForegroundColor Yellow
}

$text = $text -replace 'versionName\s*=\s*"[^"]+"', "versionName = `"$Version`""
$text = $text -replace 'versionCode\s*=\s*\d+', "versionCode = $newCode"
[System.IO.File]::WriteAllText($gradleFile, $text, $utf8)

Write-Host ""
Write-Host "版本号已更新：" -ForegroundColor Green
Write-Host "  versionName  $oldName  ->  $Version"
Write-Host "  versionCode  $oldCode  ->  $newCode"
Write-Host "  触发 tag     v$Version"
Write-Host ""

if ($Push) {
    Push-Location $repoRoot
    try {
        & git add app/build.gradle.kts
        if ($LASTEXITCODE -ne 0) { throw 'git add 失败' }
        & git commit -m "chore: bump version to $Version ($newCode)"
        if ($LASTEXITCODE -ne 0) { throw 'git commit 失败（可能没有变更）' }
        & git push origin main
        if ($LASTEXITCODE -ne 0) { throw 'git push 失败' }
        Write-Host ""
        Write-Host "已推送 main，GitHub Actions 将自动打包并发布 Release v$Version。" -ForegroundColor Green
        Write-Host "查看进度：https://github.com/pangzhongyu666/daolema/actions/workflows/release.yml"
    }
    finally {
        Pop-Location
    }
}
else {
    Write-Host "下一步（推送 main 即自动发布，无需手动打 tag）：" -ForegroundColor Cyan
    Write-Host "  git add app/build.gradle.kts"
    Write-Host "  git commit -m `"chore: bump version to $Version ($newCode)`""
    Write-Host "  git push origin main"
}
