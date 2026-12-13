$ErrorActionPreference = "Continue"
Write-Host "SONORA toolchain check" -ForegroundColor Cyan
$failed = $false
foreach ($tool in @("java","mvn","cmake","hadoop")) {
  $cmd = Get-Command $tool -ErrorAction SilentlyContinue
  if ($cmd) { Write-Host ("[OK] {0}: {1}" -f $tool,$cmd.Source) -ForegroundColor Green }
  else {
    if ($tool -eq "hadoop") { Write-Warning "hadoop command not found. Hadoop Maven Local Mode may still build, but hadoop jar requires HADOOP_HOME/bin on PATH." }
    else { Write-Host "[MISSING] $tool" -ForegroundColor Red; $failed=$true }
  }
}
if ($env:JAVA_HOME) { Write-Host "JAVA_HOME=$env:JAVA_HOME" } else { Write-Warning "JAVA_HOME is not set." }
if ($env:HADOOP_HOME) { Write-Host "HADOOP_HOME=$env:HADOOP_HOME" } else { Write-Warning "HADOOP_HOME is not set (required for Hadoop CLI/native Windows integration)." }
$cpp = Get-Command "cl" -ErrorAction SilentlyContinue
if (-not $cpp) { $cpp = Get-Command "g++" -ErrorAction SilentlyContinue }
if (-not $cpp) { $cpp = Get-Command "clang++" -ErrorAction SilentlyContinue }
if ($cpp) { Write-Host ("[OK] C++ compiler: {0}" -f $cpp.Source) -ForegroundColor Green }
else { Write-Host "[MISSING] C++17 compiler (MSVC cl, g++, or clang++)" -ForegroundColor Red; $failed=$true }
if ($failed) { exit 1 }
