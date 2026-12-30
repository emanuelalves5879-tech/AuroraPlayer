param(
    [string]$DistributionDirectory = "",
    [string]$OutputDirectory = ".\release"
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($DistributionDirectory)) {
    $candidate = ".\composeApp\build\compose\binaries\main\app\Aurora Player"
    $DistributionDirectory = $candidate
}

$source = Resolve-Path -LiteralPath $DistributionDirectory -ErrorAction Stop
if (-not (Test-Path -LiteralPath $source.Path -PathType Container)) {
    throw "Diretório de distribuição não encontrado: $DistributionDirectory"
}

$launcher = Get-ChildItem -LiteralPath $source.Path -Filter "*.exe" -File |
    Where-Object { $_.Name -like "*Aurora*" } |
    Select-Object -First 1

if (-not $launcher) {
    throw "Launcher do Aurora Player não encontrado. Execute createDistributable primeiro."
}

New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$output = Join-Path (Resolve-Path $OutputDirectory).Path "Aurora-Player-Windows-x64-Portable.zip"
if (Test-Path -LiteralPath $output) { Remove-Item -LiteralPath $output -Force }

Compress-Archive -Path (Join-Path $source.Path "*") -DestinationPath $output -CompressionLevel Optimal
Write-Host "Pacote portátil criado: $output"
