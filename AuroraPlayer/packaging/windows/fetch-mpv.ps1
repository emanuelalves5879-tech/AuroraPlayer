# Baixa a libmpv (build LGPL) para ser incluída no pacote. Só o computador que compila precisa de internet.
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$root = (Resolve-Path "$PSScriptRoot\..\..").Path
$dest = "$root\composeApp\resources\windows-x64"
$work = "$root\build\deps"
if (Test-Path "$dest\libmpv-2.dll") { Write-Host "libmpv já baixada."; return }
New-Item -ItemType Directory -Force $dest, $work | Out-Null

function Get-ReleaseAsset($repo, $pattern) {
    $release = Invoke-RestMethod "https://api.github.com/repos/$repo/releases/latest" -Headers @{ "User-Agent" = "AuroraPlayer" }
    $asset = $release.assets | Where-Object { $_.name -match $pattern } | Select-Object -First 1
    if (-not $asset) { throw "Nenhum arquivo '$pattern' na última versão de $repo." }
    $file = "$work\$($asset.name)"
    Write-Host "Baixando $($asset.name) de $repo"
    Invoke-WebRequest $asset.browser_download_url -OutFile $file -UseBasicParsing
    if (-not $asset.digest) { throw "O GitHub não informou o SHA-256 de $($asset.name)." }
    if ((Get-FileHash $file -Algorithm SHA256).Hash -ne ($asset.digest -replace "^sha256:", "")) {
        throw "SHA-256 não confere: $($asset.name)."
    }
    return $file
}

$sevenZip = Get-ReleaseAsset "ip7z/7zip" '^7zr\.exe$'
$archive = Get-ReleaseAsset "zhongfly/mpv-winbuild" '^mpv-dev-lgpl-x86_64-\d{8}-git-.*\.7z$'
& $sevenZip x $archive "-o$work\mpv" libmpv-2.dll -y | Out-Null
if ($LASTEXITCODE -ne 0) { throw "Falha ao extrair a libmpv." }
Invoke-WebRequest "https://raw.githubusercontent.com/mpv-player/mpv/master/LICENSE.LGPL" -OutFile "$dest\LICENSE-LGPL.txt" -UseBasicParsing
Set-Content "$dest\mpv-version.txt" (Split-Path $archive -Leaf)
Copy-Item "$work\mpv\libmpv-2.dll" "$dest\libmpv-2.dll"
