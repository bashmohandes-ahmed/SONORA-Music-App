$ErrorActionPreference="Stop"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw "Java 17+ not found. Install JDK 17 and configure PATH/JAVA_HOME." }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw "Maven not found. Add Maven bin to PATH." }
Push-Location (Join-Path $PSScriptRoot "..\backend")
try { mvn clean verify; if ($LASTEXITCODE -ne 0) { throw "Backend Maven verification failed ($LASTEXITCODE)." } }
finally { Pop-Location }
