param(
    [Parameter(Mandatory = $true)]
    [string]$BackupFile,
    [string]$HostName = "localhost",
    [string]$Port = "5432",
    [string]$Database = "bd_smithsoniam",
    [string]$UserName = "postgres"
)

$ErrorActionPreference = "Stop"
if (-not (Test-Path $BackupFile)) {
    throw "No existe el archivo de respaldo: $BackupFile"
}

& pg_restore "-h" $HostName "-p" $Port "-U" $UserName "-d" $Database "--clean" "--if-exists" $BackupFile
if ($LASTEXITCODE -ne 0) {
    throw "No se pudo restaurar el respaldo."
}

Write-Host "Respaldo restaurado en la base $Database."
