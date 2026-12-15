param([switch]$Benchmark)

$ErrorActionPreference = 'Stop'

$envFile = Join-Path $PSScriptRoot '..\..\..\database-labs\.env.local'
if (-not (Test-Path -LiteralPath $envFile)) {
    throw "Local database settings not found. Start the stack from database-labs first."
}

$settings = @{}
Get-Content -LiteralPath $envFile | ForEach-Object {
    $parts = $_ -split '=', 2
    if ($parts.Count -eq 2) { $settings[$parts[0]] = $parts[1] }
}

$env:JDBC_URL = 'jdbc:mysql://127.0.0.1:3307/testdb'
$env:JDBC_USER = $settings['MYSQL_USER']
$env:JDBC_PASSWORD = $settings['MYSQL_PASSWORD']

$driver = Join-Path $PSScriptRoot 'lib\mysql-connector-j-26.10.0.jar'
if (-not (Test-Path -LiteralPath $driver)) {
    throw "MySQL Connector/J was not found at $driver. See the README setup section."
}

javac -cp $driver (Join-Path $PSScriptRoot 'UserDTO.java') (Join-Path $PSScriptRoot 'JavaUtil.java') (Join-Path $PSScriptRoot 'TestJDBC.java') (Join-Path $PSScriptRoot 'AssignmentBenchmarks.java')
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

if ($Benchmark) {
    java -cp "$PSScriptRoot;$driver" AssignmentBenchmarks
} else {
    java -cp "$PSScriptRoot;$driver" TestJDBC
}
exit $LASTEXITCODE
