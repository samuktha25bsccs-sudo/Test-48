#!/usr/bin/env pwsh
# Publish the signed Autiroutine APK as a GitHub Release asset.
# Usage: .\scripts\release-apk.ps1 -ApkPath ".\native\app\build\outputs\apk\release\app-release.apk"
param(
    [Parameter(Mandatory = $true)][string]$ApkPath,
    [string]$Repo = "samuktha25bsccs-sudo/Test-48",
    [string]$Tag = "v1.0.0"
)

$ErrorActionPreference = "Stop"
$ApkFull = (Resolve-Path $ApkPath).Path

# Reuse the GitHub token already stored by Git Credential Manager.
$credInput = "protocol=https`nhost=github.com`n`n"
$cred = ($credInput | git credential fill 2>$null) | Where-Object { $_ -match '^(username|password)=' }
$token = ($cred | Where-Object { $_ -like 'password=*' } | Select-Object -First 1).Substring(9)
if (-not $token) { throw "No GitHub credential found. Run 'git credential fill' first." }

$headers = @{
    Authorization = "Bearer $token"
    Accept        = "application/vnd.github+json"
    "X-GitHub-Api-Version" = "2022-11-28"
    "User-Agent"  = "autiroutine-release"
}

$api = "https://api.github.com/repos/$Repo"
$release = $null
try {
    $release = Invoke-RestMethod -Uri "$api/releases/tags/$Tag" -Headers $headers -Method Get
} catch {
    if ($_.Exception.Response.StatusCode.value__ -ne 404) { throw }
}

if (-not $release) {
    $body = @{
        tag_name         = $Tag
        name             = "Autiroutine $Tag"
        body             = "Signed Android APK for Autiroutine — a calm visual daily routine app for autistic children and caregivers."
        draft            = $false
        prerelease       = $false
    } | ConvertTo-Json
    $release = Invoke-RestMethod -Uri "$api/releases" -Headers $headers -Method Post -Body $body -ContentType "application/json"
}

$assetName = "Autiroutine.apk"
$uploadUrl = "https://uploads.github.com/repos/$Repo/releases/$($release.id)/assets?name=$assetName"
$uploadHeaders = $headers.Clone()
$uploadHeaders["Content-Type"] = "application/vnd.android.package-archive"

$existing = @($release.assets | Where-Object { $_.name -eq $assetName })
foreach ($a in $existing) {
    Invoke-RestMethod -Uri "$api/releases/assets/$($a.id)" -Headers $headers -Method Delete | Out-Null
}

$asset = Invoke-RestMethod -Uri $uploadUrl -Headers $uploadHeaders -Method Post -InFile $ApkFull
Write-Output "APK_URL=$($asset.browser_download_url)"
Write-Output "RELEASE_URL=$($release.html_url)"
