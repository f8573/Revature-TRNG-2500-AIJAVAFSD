param(
    [switch]$CompileOnly
)

$ErrorActionPreference = 'Stop'
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw 'Apache Maven is required. Install Maven and make sure mvn is available in PATH.'
}

Push-Location $PSScriptRoot
try {
    mvn compile
    if ($LASTEXITCODE -ne 0) {
        throw 'Compilation failed.'
    }

    Write-Host 'Compilation succeeded.'
    if (-not $CompileOnly) {
        mvn exec:java
        if ($LASTEXITCODE -ne 0) {
            throw 'The banking application did not start successfully.'
        }
    }
}
finally {
    Pop-Location
}
