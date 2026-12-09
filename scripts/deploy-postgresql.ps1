param(
    [string]$HostName = "172.17.44.138",
    [string]$Port = "5432",
    [string]$Database = "bd_smithsoniam",
    [string]$UserName = "alumno",
    [string]$SqlFile = ".\database\museo-smithsoniano.sql"
)

$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

if (-not (Test-Path $SqlFile)) {
    throw "No existe el script SQL: $SqlFile"
}

$credential = Get-Credential -UserName $UserName -Message "Credenciales de PostgreSQL"
$password = $credential.GetNetworkCredential().Password

$environmentBackup = $env:PGPASSWORD
$env:PGPASSWORD = $plainPassword

try {
    $databaseExists = & psql "-h" $HostName "-p" $Port "-U" $UserName "-d" "postgres" "-tAc" "SELECT 1 FROM pg_database WHERE datname='$Database'"
    if ($LASTEXITCODE -ne 0) {
        throw "No se pudo consultar PostgreSQL."
    }

    if ($databaseExists -ne "1") {
        throw "La base '$Database' no existe. El administrador de PostgreSQL debe crearla antes de ejecutar el script."
    }

    & psql "-h" $HostName "-p" $Port "-U" $UserName "-d" $Database "-v" "ON_ERROR_STOP=1" "-f" $SqlFile
    if ($LASTEXITCODE -ne 0) {
        throw "Falló la ejecución del script SQL."
    }
}
finally {
    $env:PGPASSWORD = $environmentBackup
}

Write-Host "Base de datos restaurada correctamente en $HostName:$Port/$Database"
