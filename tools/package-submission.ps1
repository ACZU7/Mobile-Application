param(
    [string]$GroupId = 'GROUPID_PENDING',
    [Parameter(Mandatory = $true)][string]$StudentNumber,
    [string]$VideoPath,
    [string]$ReviewLabel,
    [switch]$Review
)
$ErrorActionPreference = 'Stop'
if ($GroupId -notmatch '^[A-Za-z0-9_-]+$' -or $StudentNumber -notmatch '^\d+$') {
    throw 'Use an alphanumeric group identifier and a numeric student number.'
}
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$reportPath = Join-Path $projectRoot 'docs/submission/Contribution_Mini_Report.docx'
$designPath = Join-Path $projectRoot 'docs/submission/Bristol-City-Companion-Design-Document.pdf'
foreach ($requiredPath in @($reportPath, $designPath)) {
    if (-not (Test-Path -LiteralPath $requiredPath -PathType Leaf)) { throw "Missing required document: $requiredPath" }
}
if (-not $Review -and $GroupId -eq 'GROUPID_PENDING') { throw 'Supply the agreed Group ID, or use -Review for an incomplete review package.' }
if ($ReviewLabel -and (-not $Review -or $ReviewLabel -notmatch '^[A-Za-z0-9_-]+$')) {
    throw 'ReviewLabel is only available with -Review and must contain letters, numbers, underscores or hyphens.'
}
if ($VideoPath) { $VideoPath = (Resolve-Path -LiteralPath $VideoPath).Path }
if (-not $Review -and -not $VideoPath) {
    throw 'Provide -VideoPath, or use -Review. If linking the video in the mini report, package manually after checking access and signatures.'
}
$outputRoot = Join-Path $projectRoot 'submission-output'
New-Item -ItemType Directory -Force -Path $outputRoot | Out-Null
$prefix = if ($Review) { 'REVIEW_MACoursework' } else { 'MACoursework' }
$suffix = if ($ReviewLabel) { "_$ReviewLabel" } else { '' }
$zipPath = Join-Path $outputRoot "${prefix}_${GroupId}_${StudentNumber}${suffix}.zip"
if (Test-Path -LiteralPath $zipPath) { throw "Archive exists; preserve it before making another: $zipPath" }
# Include new source files as well as tracked files. Build products and private tooling are excluded.
$files = @(git -C $projectRoot ls-files --cached --others --exclude-standard) | Sort-Object -Unique
if ($LASTEXITCODE -ne 0) { throw 'Could not enumerate project files.' }
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [System.IO.Compression.ZipFile]::Open($zipPath, [System.IO.Compression.ZipArchiveMode]::Create)
function Add-PackageFile([string]$Source, [string]$Destination) {
    [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $Source, $Destination, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
}
try {
    foreach ($file in $files) {
        if ($file -match '(^|/)(\.idea|\.git|\.gradle|\.kotlin|\.tooling|build|submission-output)/' -or
            $file -match '(^|/)(local\.properties|\.env[^/]*|.*\.(jks|keystore))$' -or
            $file -match '\.docx$' -or $file -match '^docs/submission/.*\.pdf$') { continue }
        $absolute = Join-Path $projectRoot $file
        if (Test-Path -LiteralPath $absolute -PathType Leaf) { Add-PackageFile $absolute "AndroidStudioProject/$file" }
    }
    Add-PackageFile $reportPath 'Contribution_Mini_Report.docx'
    Add-PackageFile $designPath 'Bristol-City-Companion-Design-Document.pdf'
    if ($VideoPath) { Add-PackageFile $VideoPath ("Video/" + [System.IO.Path]::GetFileName($VideoPath)) }
    if ($Review) {
        $entry = $archive.CreateEntry('REVIEW_PACKAGE_NOT_FINAL.txt')
        $writer = New-Object System.IO.StreamWriter($entry.Open())
        try { $writer.WriteLine('Review package. Confirm Group ID, both student details/signatures and the final group video under eight minutes before individual submission. This contains the current working source, including uncommitted improvements.'); }
        finally { $writer.Dispose() }
    }
} finally { $archive.Dispose() }
Write-Output $zipPath
