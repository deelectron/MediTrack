# Compiles all sources into ./out (uses JAVA_HOME if set, otherwise PATH)
$javac = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\javac.exe" } else { "javac" }
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
& $javac --release 17 -d out $files
if ($LASTEXITCODE -eq 0) { Write-Host "Build OK" }
