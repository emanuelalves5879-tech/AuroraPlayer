# Mede o espaço usado pelo Aurora Player. Somente leitura: nada é apagado ou alterado.
$ErrorActionPreference = "Continue"
$root = (Resolve-Path "$PSScriptRoot/../..").Path
$report = New-Object System.Collections.Generic.List[string]
function Add($text) { $report.Add($text); Write-Host $text }
function Files($path) {
    if ($path -and (Test-Path -LiteralPath $path)) { Get-ChildItem -LiteralPath $path -Recurse -File -Force -ErrorAction SilentlyContinue }
}
function Size($path) { [long](Files $path | Measure-Object Length -Sum).Sum }
function MB($bytes) { "{0:N1} MB" -f ($bytes / 1MB) }
function Line($label, $path) {
    if ($path -and (Test-Path -LiteralPath $path)) { Add ("  {0}: {1}" -f $label, (MB (Size $path))) }
    else { Add "  ${label}: não encontrado" }
}

Add "Aurora Player - medição de armazenamento ($(Get-Date -Format 'yyyy-MM-dd HH:mm'))"

$installed = Join-Path $env:LOCALAPPDATA "Programs/AuroraPlayer"
$built = Join-Path $root "composeApp/build/compose/binaries/main/app/AuroraPlayer"
foreach ($entry in @(@("Instalado", $installed), @("Gerado pela compilação", $built))) {
    $name, $path = $entry
    Add ""
    Add "$name ($path)"
    if (-not (Test-Path -LiteralPath $path)) { Add "  não encontrado"; continue }
    Line "Total" $path
    Line "Runtime Java" (Join-Path $path "runtime")
    Line "Bibliotecas" (Join-Path $path "app")
    Add "  Maiores arquivos:"
    Files $path | Sort-Object Length -Descending | Select-Object -First 12 | ForEach-Object {
        Add ("    {0,10}  {1}" -f (MB $_.Length), $_.Name)
    }
}

Add ""
Add "Código de outras plataformas dentro das bibliotecas (tamanho compactado)"
Add-Type -AssemblyName System.IO.Compression.FileSystem
Files (Join-Path $built "app") | Where-Object { $_.Name -match '^(sqlite-jdbc|jna)-.*\.jar$' } | ForEach-Object {
    $zip = [IO.Compression.ZipFile]::OpenRead($_.FullName)
    $extra = 0L
    foreach ($e in $zip.Entries) {
        $native = $e.FullName -match '^org/sqlite/native/' -or $e.FullName -match '^com/sun/jna/(win32|linux|darwin|sunos|aix|freebsd|openbsd|dragonflybsd)[^/]*/'
        if ($native -and $e.FullName -notmatch '^org/sqlite/native/Windows/x86_64/|^com/sun/jna/win32-x86-64/') { $extra += $e.CompressedLength }
    }
    $zip.Dispose()
    Add ("  {0}: {1} de {2}" -f $_.Name, (MB $extra), (MB $_.Length))
}

$data = Join-Path $env:LOCALAPPDATA "AuroraPlayer"
Add ""
Add "Dados do aplicativo ($data)"
Line "Total" $data
Line "Banco de dados" (Join-Path $data "library.db")
Line "Capas e miniaturas (inclui músicas)" (Join-Path $data "covers")
Line "  das quais, baixadas da internet" (Join-Path $data "covers/online")
Line "Pôsteres e cenas de episódios" (Join-Path $data "posters")
Line "Log de erros" (Join-Path $data "erros.log")
$images = @(Files (Join-Path $data "covers")) + @(Files (Join-Path $data "posters"))
$repeated = $images | Group-Object { (Get-FileHash -LiteralPath $_.FullName).Hash } | Where-Object { $_.Count -gt 1 }
$waste = 0L
foreach ($group in $repeated) { $waste += $group.Group[0].Length * ($group.Count - 1) }
Add "  Imagens repetidas: $(@($repeated).Count) grupo(s), $(MB $waste) a mais"

Add ""
Add "Sobras em arquivos temporários (criadas pelos testes da compilação)"
$temp = @(Get-ChildItem -Path ([IO.Path]::GetTempPath()) -Filter "aurora-*" -Force -ErrorAction SilentlyContinue)
$tempSize = 0L
foreach ($item in $temp) { if ($item.PSIsContainer) { $tempSize += Size $item.FullName } else { $tempSize += $item.Length } }
Add "  $($temp.Count) item(ns), $(MB $tempSize)"

Add ""
Add "Somente neste computador de desenvolvimento (não vai para quem instala)"
Line "Esta pasta do projeto" $root
$parent = Split-Path (Split-Path $root -Parent) -Parent
if ((Split-Path $parent -Leaf) -like "AuroraPlayer*") { Line "Todas as versões em $parent" $parent }
Line "Cache do Gradle" (Join-Path $env:USERPROFILE ".gradle")
Line "Instalador gerado" (Join-Path $root "Instalador/AuroraPlayer-Setup.exe")

$file = Join-Path $root "relatorio-armazenamento.txt"
Set-Content -LiteralPath $file -Value $report -Encoding UTF8
Write-Host ""
Write-Host "Relatório salvo em $file" -ForegroundColor Green
