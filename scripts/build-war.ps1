param(
    [ValidateSet("SkipTests", "RunTests")]
    [string]$Mode = "RunTests"
)

$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

if ($Mode -eq "RunTests") {
    & .\mvnw.cmd clean package
} else {
    & .\mvnw.cmd clean package -DskipTests
}

if ($LASTEXITCODE -ne 0) {
    throw "No se pudo compilar el artefacto WAR."
}

$war = Get-ChildItem -Path ".\target" -Filter "*.war" -File |
    Where-Object { $_.Name -notlike "*.original" } |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1

if ($null -eq $war) {
    throw "Maven terminó, pero no se encontró el archivo WAR."
}

Write-Host "Artefacto listo: $($war.FullName)"
