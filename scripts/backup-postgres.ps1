param(
    [string]$OutputDirectory = ".\backups",
    [string]$HostName = "localhost",
    [string]$Port = "5432",
    [string]$Database = "bd_smithsoniam",
    [string]$UserName = "postgres"
)

$ErrorActionPreference = "Stop"
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$backupFile = Join-Path $OutputDirectory "museo-$timestamp.dump"

& pg_dump "-h" $HostName "-p" $Port "-U" $UserName "-Fc" "-f" $backupFile $Database
if ($LASTEXITCODE -ne 0) {
    throw "No se pudo crear el respaldo."
}

Write-Host "Respaldo creado: $backupFile"
