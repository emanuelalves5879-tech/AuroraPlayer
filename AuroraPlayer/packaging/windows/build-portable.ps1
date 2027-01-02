# Testa, empacota, gera o ZIP portátil e valida o executável extraído dele.
$ErrorActionPreference = "Stop"
$root = Resolve-Path "$PSScriptRoot\..\.."
Set-Location $root

& "$PSScriptRoot\fetch-mpv.ps1"
& "$PSScriptRoot\fetch-fpcalc.ps1"

.\gradlew.bat desktopTest createDistributable --no-daemon
if ($LASTEXITCODE -ne 0) { throw "Falha na compilação ou nos testes." }

$app = "composeApp\build\compose\binaries\main\app\AuroraPlayer"
$zip = "build\AuroraPlayer-Portable.zip"
$check = "build\portable-check"
New-Item -ItemType Directory -Force build | Out-Null
Remove-Item -Recurse -Force $zip, $check -ErrorAction SilentlyContinue
# Instruções e licenças acompanham o executável.
$resources = "composeApp\resources\windows-x64"
$mpv = (Get-Content "$resources\mpv-version.txt" -Raw).Trim()
Copy-Item "$PSScriptRoot\LEIA-ME.txt" "$app\LEIA-ME.txt" -Force
$notices = @(
    (Get-Content "docs\LICENSES.md" -Raw -Encoding UTF8),
    "libmpv incluída: $mpv",
    "Código-fonte: https://github.com/mpv-player/mpv e https://github.com/zhongfly/mpv-winbuild",
    "fpcalc 1.6.0 (Chromaprint, inclui bibliotecas FFmpeg): https://github.com/acoustid/chromaprint",
    "",
    (Get-Content "$resources\LICENSE-LGPL.txt" -Raw)
)
Set-Content "$app\LICENCAS.txt" $notices -Encoding UTF8

Compress-Archive -Path $app -DestinationPath $zip
Expand-Archive -Path $zip -DestinationPath $check

# Sem Java no ambiente: o executável precisa usar o runtime incluído.
$env:JAVA_HOME = $null
$env:JAVA_TOOL_OPTIONS = $null
$env:Path = "$env:SystemRoot\System32;$env:SystemRoot"

$exe = "$root\$check\AuroraPlayer\AuroraPlayer.exe"
if (-not (Test-Path "$root\$check\AuroraPlayer\runtime")) { throw "Runtime Java ausente." }
$p = Start-Process -FilePath $exe -ArgumentList "--smoke-test" -PassThru
$null = $p.Handle
if (-not $p.WaitForExit(90000)) { $p.Kill(); throw "A janela não concluiu o teste em 90 s." }
if ($p.ExitCode -ne 0) { throw "AuroraPlayer.exe terminou com código $($p.ExitCode)." }
$hash = (Get-FileHash $zip -Algorithm SHA256).Hash
Set-Content "$zip.sha256" "$hash  AuroraPlayer-Portable.zip"
Write-Host "OK: $zip"
