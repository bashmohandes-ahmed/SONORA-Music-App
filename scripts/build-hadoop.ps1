$ErrorActionPreference="Stop"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw "Java 17+ not found." }
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw "Maven not found." }
if (-not $env:HADOOP_HOME) { Write-Warning "HADOOP_HOME is not set. Building the self-contained Hadoop Local Mode JAR; set HADOOP_HOME for Hadoop CLI/Windows native integration." }
Push-Location (Join-Path $PSScriptRoot "..\analytics-hadoop")
try { mvn clean package; if ($LASTEXITCODE -ne 0) { throw "Hadoop analytics Maven build failed ($LASTEXITCODE)." } }
finally { Pop-Location }
