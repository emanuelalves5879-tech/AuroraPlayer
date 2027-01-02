# Baixa o fpcalc (Chromaprint), usado para identificar músicas pelo som. Versão fixa e conferida.
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$root = (Resolve-Path "$PSScriptRoot/../..").Path
$dest = "$root/composeApp/resources/windows-x64"
$work = "$root/build/deps"
if (Test-Path "$dest/fpcalc.exe") { Write-Host "fpcalc já baixado."; return }
New-Item -ItemType Directory -Force $dest, $work | Out-Null

$name = "chromaprint-fpcalc-1.6.0-windows-x86_64"
$zip = "$work/$name.zip"
Invoke-WebRequest "https://github.com/acoustid/chromaprint/releases/download/v1.6.0/$name.zip" -OutFile $zip -UseBasicParsing
if ((Get-FileHash $zip -Algorithm SHA256).Hash -ne "30179d3d0dc4cc92f1a0995c1a2e523fb4867724c2ee6a6ceae474f8e4d6937a") {
    throw "SHA-256 não confere: $name.zip."
}
Expand-Archive -Path $zip -DestinationPath $work -Force
Copy-Item "$work/$name/fpcalc.exe" "$dest/fpcalc.exe"
