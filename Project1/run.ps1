param(
    [switch]$CompileOnly
)

$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$classesDirectory = Join-Path $projectRoot 'target\classes'
$driverCandidates = @()

if ($env:BANKING_JDBC_JAR) {
    $driverCandidates += $env:BANKING_JDBC_JAR
}
$driverCandidates += Join-Path $projectRoot 'lib\mysql-connector-j-26.10.0.jar'
$driverCandidates += Join-Path $projectRoot '..\week4\Day4-JDBC\Solutions\lib\mysql-connector-j-26.10.0.jar'
$driverJar = $driverCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1

if (-not $driverJar) {
    throw 'MySQL Connector/J was not found. Set BANKING_JDBC_JAR or install dependencies with Maven.'
}

New-Item -ItemType Directory -Force -Path $classesDirectory | Out-Null
$sources = Get-ChildItem -Path (Join-Path $projectRoot 'src\main\java') -Filter '*.java' -Recurse |
    Select-Object -ExpandProperty FullName

if (-not $sources) {
    throw 'No Java source files were found under src\main\java.'
}

javac --release 8 -encoding UTF-8 -cp $driverJar -d $classesDirectory $sources
if ($LASTEXITCODE -ne 0) {
    throw 'Compilation failed.'
}

Write-Host 'Compilation succeeded.'
if (-not $CompileOnly) {
    $runtimeClasspath = "$classesDirectory;$driverJar"
    java -cp $runtimeClasspath com.banking.Main
}
