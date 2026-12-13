$ErrorActionPreference="Stop"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw "Java 17+ not found." }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw "Maven not found." }
Push-Location (Join-Path $PSScriptRoot "..\backend")
try { mvn spring-boot:run; if ($LASTEXITCODE -ne 0) { throw "Spring Boot exited with code $LASTEXITCODE." } }
finally { Pop-Location }
