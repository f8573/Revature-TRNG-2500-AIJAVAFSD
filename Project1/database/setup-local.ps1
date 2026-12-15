$ErrorActionPreference = 'Stop'

$environmentFile = Join-Path $PSScriptRoot '..\..\database-labs\.env.local'
$schemaFile = Join-Path $PSScriptRoot 'schema.sql'
$containerName = 'revature-mysql-lab'

if (-not (Test-Path -LiteralPath $environmentFile)) {
    throw "Local database credentials were not found at $environmentFile. Start the shared database-labs stack first."
}

$environmentLines = Get-Content -LiteralPath $environmentFile
$rootLine = $environmentLines | Where-Object { $_ -match '^MYSQL_ROOT_PASSWORD=' } | Select-Object -First 1
$userLine = $environmentLines | Where-Object { $_ -match '^MYSQL_USER=' } | Select-Object -First 1
if (-not $rootLine -or -not $userLine) {
    throw 'The local environment file does not define MYSQL_ROOT_PASSWORD and MYSQL_USER.'
}

$rootPassword = $rootLine.Substring('MYSQL_ROOT_PASSWORD='.Length).Trim().Trim('"').Trim("'")
$databaseUser = $userLine.Substring('MYSQL_USER='.Length).Trim().Trim('"').Trim("'")
if ($databaseUser -notmatch '^[A-Za-z0-9_]+$') {
    throw 'The configured MySQL username contains unsupported characters.'
}

$sql = Get-Content -LiteralPath $schemaFile -Raw
$sql += "`nGRANT ALL PRIVILEGES ON banking_db.* TO '$databaseUser'@'%';`nFLUSH PRIVILEGES;`n"
$sql | docker exec -i --env "MYSQL_PWD=$rootPassword" $containerName mysql --user=root
if ($LASTEXITCODE -ne 0) {
    throw 'Could not create the banking schema or grant the local application user access.'
}

Write-Host 'Banking database schema is ready for the local application user.'
