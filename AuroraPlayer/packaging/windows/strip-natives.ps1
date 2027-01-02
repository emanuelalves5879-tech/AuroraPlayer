# Remove das bibliotecas o código nativo de outros sistemas; o pacote é só para Windows x64.
param([Parameter(Mandatory)][string]$Libraries)
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem

# As pastas nativas do JNA têm hífen (ex.: win32-x86); sem hífen, como com/sun/jna/win32/, é código Java.
$native = '^org/sqlite/native/|^com/sun/jna/(win32|linux|darwin|sunos|aix|freebsd|openbsd|dragonflybsd)-[^/]*/'
$keep = '^org/sqlite/native/Windows/x86_64/|^com/sun/jna/win32-x86-64/'
Get-ChildItem -LiteralPath $Libraries -Filter *.jar | Where-Object { $_.Name -match '^(sqlite-jdbc|jna)-' } | ForEach-Object {
    $before = $_.Length
    $zip = [IO.Compression.ZipFile]::Open($_.FullName, 'Update')
    try {
        $remove = @($zip.Entries | Where-Object { $_.FullName -cmatch $native -and $_.FullName -cnotmatch $keep })
        if ($remove | Where-Object { $_.FullName -like '*.class' }) { throw "A limpeza apagaria código Java em $($_.Name)." }
        $remove | ForEach-Object { $_.Delete() }
    } finally {
        $zip.Dispose()
    }
    $after = (Get-Item -LiteralPath $_.FullName).Length
    Write-Host ("{0}: {1:N1} MB -> {2:N1} MB" -f $_.Name, ($before / 1MB), ($after / 1MB))
}
