$ErrorActionPreference="Stop"
& (Join-Path $PSScriptRoot "check-tools.ps1")
if ($LASTEXITCODE -ne 0) { throw "Toolchain check failed." }
& (Join-Path $PSScriptRoot "build-backend.ps1")
& (Join-Path $PSScriptRoot "build-hadoop.ps1")
$cpp=Join-Path $PSScriptRoot "..\cpp-engine"
$build=Join-Path $cpp "build"
if (-not (Get-Command cmake -ErrorAction SilentlyContinue)) { throw "CMake not found." }
Push-Location $cpp
try {
 cmake -S . -B $build
 if ($LASTEXITCODE -ne 0) { throw "CMake configure failed." }
 cmake --build $build --config Release
 if ($LASTEXITCODE -ne 0) { throw "C++ build failed." }
 ctest --test-dir $build -C Release --output-on-failure
 if ($LASTEXITCODE -ne 0) { throw "CTest failed." }
} finally { Pop-Location }
Write-Host "All configured SONORA builds and tests completed." -ForegroundColor Green
