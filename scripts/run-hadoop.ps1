param(
 [ValidateSet("song","top","user","event")][string]$Mode="song",
 [string]$InputPath="input/listening-events.jsonl",
 [string]$OutputPath="output/analytics"
)
$ErrorActionPreference="Stop"
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw "Java 17+ not found." }
$project=Join-Path $PSScriptRoot "..\analytics-hadoop"
$jar=Join-Path $project "target\sonora-hadoop-analytics-1.1.0.jar"
if (-not (Test-Path $jar)) { throw "Analytics JAR not found. Run scripts\build-hadoop.ps1 first." }
$in=if ([IO.Path]::IsPathRooted($InputPath)) {$InputPath} else {Join-Path $project $InputPath}
$out=if ([IO.Path]::IsPathRooted($OutputPath)) {$OutputPath} else {Join-Path $project $OutputPath}
if (-not (Test-Path $in)) { throw "Input JSONL not found: $in" }
if (Test-Path $out) { throw "Output already exists: $out. Delete it or choose another output path." }
Push-Location $project
try { java -Dmapreduce.framework.name=local -Dfs.defaultFS=file:/// -jar $jar $Mode $in $out; if ($LASTEXITCODE -ne 0) { throw "Hadoop Local Mode job failed ($LASTEXITCODE)." } }
finally { Pop-Location }
