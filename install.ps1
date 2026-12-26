[CmdletBinding()]
param([string]$Serial, [string]$Repo)
$ErrorActionPreference = 'Stop'
$localApk = Join-Path $PSScriptRoot 'Laddu-Apple-TV.apk'
$localChecks = Join-Path $PSScriptRoot 'SHA256SUMS'
$offline = (Test-Path -LiteralPath $localApk) -or (Test-Path -LiteralPath $localChecks)
if (-not $offline -and -not $Repo) {
    $origin = git -C $PSScriptRoot remote get-url origin
    if ($LASTEXITCODE -or $origin -cnotmatch '^(?:https://github\.com/|git@github\.com:)(.+)$') {
        throw 'Pass -Repo owner/repo for a GitHub release.'
    }
    $Repo = $Matches[1] -replace '\.git$', ''
}
if (-not $offline -and $Repo -cnotmatch '^[A-Za-z0-9][A-Za-z0-9-]*/[A-Za-z0-9][A-Za-z0-9._-]*$') { throw 'Invalid repository.' }
function Invoke-Bridge {
    $response = & adb @args
    if ($LASTEXITCODE) { throw "ADB failed. $response" }
    $response
}
$online = @(Invoke-Bridge devices | ForEach-Object {
    if ($_ -cmatch '^(\S+)\s+device(?:\s|$)') { $Matches[1] }
})
if (-not $Serial) {
    if ($online.Count -ne 1) { throw 'Connect one authorized TV or pass -Serial.' }
    $Serial = $online[0]
}
if ($online -cnotcontains $Serial -or $Serial.StartsWith('-')) { throw 'TV must be online and authorized.' }
$api = Invoke-Bridge -s $Serial shell getprop ro.build.version.sdk
if ($api -notmatch '^\d+$' -or [int]$api -lt 26) { throw 'Android TV 8.0 or later required.' }
if ((Invoke-Bridge -s $Serial shell pm list features) -cnotcontains 'feature:android.software.leanback') {
    throw 'Device does not advertise Android TV support.'
}
$folder = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ([IO.Path]::GetRandomFileName()))
try {
    $base = "https://github.com/$Repo/releases/download/v1.0.0"
    $apk = Join-Path $folder.FullName 'Laddu-Apple-TV.apk'
    $checks = Join-Path $folder.FullName 'SHA256SUMS'
    if ($offline) {
        Copy-Item -LiteralPath $localChecks -Destination $checks
        Copy-Item -LiteralPath $localApk -Destination $apk
    } else {
        Invoke-WebRequest -UseBasicParsing -Uri "$base/SHA256SUMS" -OutFile $checks -TimeoutSec 180
        Invoke-WebRequest -UseBasicParsing -Uri "$base/Laddu-Apple-TV.apk" -OutFile $apk -TimeoutSec 180
    }
    $actual = (Get-FileHash -Algorithm SHA256 -LiteralPath $apk).Hash
    $entries = @(Get-Content -LiteralPath $checks | Where-Object { $_ -match '^[a-f0-9]{64}\s+Laddu-Apple-TV\.apk$' })
    if ($entries.Count -ne 1 -or $entries[0].Substring(0,64) -ne $actual) { throw 'SHA256SUMS mismatch.' }
    if ($actual -ne '63da87457381de1f24bde81e97cf6c9f2e4a55a6ebef97bcaaa12974620bf094') { throw 'Unexpected release APK.' }
    $signer = '3ca2db456d1a165475623022f1a7bb194a751a83c3a5565f2d738b5625e3df1d'
    if (Get-Command apksigner -ErrorAction SilentlyContinue) {
        $certs = @(apksigner verify --print-certs $apk | ForEach-Object {
            if ($_ -match '^Signer #\d+ certificate SHA-256 digest: (\S+)$') { $Matches[1] }
        })
        if ($LASTEXITCODE -or $certs.Count -ne 1 -or $certs[0] -ne $signer) { throw 'Invalid APK signature.' }
    }
    Write-Host "Installing Laddu Apple TV on $Serial"
    $result = @(Invoke-Bridge -s $Serial install -r $apk)
    if ($result -cnotcontains 'Success') { throw "Install failed. $result" }
    Invoke-Bridge -s $Serial shell am start -W -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -n org.laddu.appletv/.MainActivity
} finally {
    Remove-Item -LiteralPath $folder.FullName -Recurse -Force
}
