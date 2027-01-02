# Gera o instalador do Aurora Player. Quem instala o aplicativo não precisa deste script.
$ErrorActionPreference = "Stop"
$root = (Resolve-Path "$PSScriptRoot\..\..").Path
Set-Location $root

if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\javac.exe")) {
    $jdk = Get-ChildItem "C:\Program Files\Eclipse Adoptium\jdk-21*" -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $jdk) { throw "JDK 21 não encontrado. Instale o Temurin 21 em https://adoptium.net" }
    $env:JAVA_HOME = $jdk.FullName
}

& "$PSScriptRoot\fetch-mpv.ps1"
& "$PSScriptRoot\fetch-fpcalc.ps1"

# Instruções e licenças vão dentro da instalação (pasta app\resources).
$resources = "composeApp\resources\windows-x64"
$mpv = (Get-Content "$resources\mpv-version.txt" -Raw).Trim()
Copy-Item "$PSScriptRoot\LEIA-ME.txt" "$resources\LEIA-ME.txt" -Force
$notices = @(
    (Get-Content "docs\LICENSES.md" -Raw -Encoding UTF8),
    "libmpv incluída: $mpv",
    "Código-fonte: https://github.com/mpv-player/mpv e https://github.com/zhongfly/mpv-winbuild",
    "fpcalc 1.6.0 (Chromaprint, inclui bibliotecas FFmpeg): https://github.com/acoustid/chromaprint",
    "",
    (Get-Content "$resources\LICENSE-LGPL.txt" -Raw)
)
Set-Content "$resources\LICENCAS.txt" $notices -Encoding UTF8

.\gradlew.bat desktopTest createDistributable --no-daemon
if ($LASTEXITCODE -ne 0) { throw "Falha na compilação ou nos testes." }

# Reduz o pacote antes do teste, para o teste validar o que será instalado.
& "$PSScriptRoot\strip-natives.ps1" -Libraries "$root\composeApp\build\compose\binaries\main\app\AuroraPlayer\app"

# O aplicativo é testado sem o Java do computador, como na máquina de quem vai instalar.
$exe = "$root\composeApp\build\compose\binaries\main\app\AuroraPlayer\AuroraPlayer.exe"
$javaHome = $env:JAVA_HOME
$path = $env:Path
$env:JAVA_HOME = $null
$env:Path = "$env:SystemRoot\System32;$env:SystemRoot"
$errors = "$root\composeApp\build\smoke-error.txt"
$p = Start-Process -FilePath $exe -ArgumentList "--smoke-test" -PassThru -RedirectStandardError $errors
$null = $p.Handle
$finished = $p.WaitForExit(90000)
$env:JAVA_HOME = $javaHome
$env:Path = $path
if (-not $finished) { $p.Kill(); throw "A janela não concluiu o teste em 90 s." }
if ($p.ExitCode -ne 0) {
    # Mostra a causa no próprio log, para não ser preciso procurar em outro lugar.
    Get-Content $errors -ErrorAction SilentlyContinue | Select-Object -First 40 | Write-Host
    Get-ChildItem "$env:TEMP\aurora-dados*\erros.log" -ErrorAction SilentlyContinue |
        Sort-Object LastWriteTime | Select-Object -Last 1 | Get-Content | Select-Object -First 40 | Write-Host
}
if ($p.ExitCode -ne 0) { throw "AuroraPlayer.exe terminou com código $($p.ExitCode)." }

# O Inno Setup só é necessário no computador que gera o instalador.
function Find-Iscc {
    @("${env:ProgramFiles(x86)}\Inno Setup 6\ISCC.exe", "$env:ProgramFiles\Inno Setup 6\ISCC.exe",
      "$env:LOCALAPPDATA\Programs\Inno Setup 6\ISCC.exe") | Where-Object { Test-Path $_ } | Select-Object -First 1
}
$iscc = Find-Iscc
if (-not $iscc) {
    Write-Host "Instalando o Inno Setup 6 pelo winget..."
    winget install --id JRSoftware.InnoSetup -e -s winget --accept-package-agreements --accept-source-agreements
    $iscc = Find-Iscc
    if (-not $iscc) { throw "Inno Setup 6 não encontrado. Baixe em https://jrsoftware.org/isdl.php e rode de novo." }
}

$version = [regex]::Match((Get-Content "composeApp\src\commonMain\kotlin\com\aurora\player\AppInfo.kt" -Raw), 'VERSION = "([\d.]+)"').Groups[1].Value
$app = Split-Path $exe -Parent
& $iscc "/DAppVersion=$version" "/DSourceDir=$app" "/DOutputDir=$root\Instalador" "$PSScriptRoot\AuroraPlayer.iss"
if ($LASTEXITCODE -ne 0) { throw "O Inno Setup não conseguiu criar o instalador." }

$setup = "$root\Instalador\AuroraPlayer-Setup.exe"
Write-Host ""
Write-Host "Instalador pronto: $setup" -ForegroundColor Green
Start-Process explorer.exe "/select,`"$setup`""
