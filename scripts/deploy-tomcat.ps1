param(
    [string]$ServerUrl = "http://172.17.42.107:8085",
    [string]$WarFile = ".\target\museo-smithsoniano-0.0.1-SNAPSHOT.war",
    [string]$ContextPath = "/museo-smithsoniano",
    [string]$UserName = "admin"
)

$ErrorActionPreference = "Stop"
Set-Location (Split-Path -Parent $PSScriptRoot)

$resolvedWar = Resolve-Path $WarFile -ErrorAction Stop
$credential = Get-Credential -UserName $UserName -Message "Credenciales del administrador de Tomcat"
$password = $credential.GetNetworkCredential().Password
$encodedCredentials = [Convert]::ToBase64String(
    [Text.Encoding]::ASCII.GetBytes("${UserName}:${password}")
)

$deployUrl = "$ServerUrl/manager/text/deploy?path=$([Uri]::EscapeDataString($ContextPath))&update=true"

try {
    $response = Invoke-RestMethod `
        -Method Put `
        -Uri $deployUrl `
        -InFile $resolvedWar `
        -ContentType "application/octet-stream" `
        -Headers @{ Authorization = "Basic $encodedCredentials" }

    Write-Host $response
}
finally {
    $encodedCredentials = $null
    $password = $null
}
