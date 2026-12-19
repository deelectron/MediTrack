# Builds, then runs the manual TestRunner. Exit code 1 if any test fails.
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { "java" }
& "$PSScriptRoot\build.ps1"
if ($LASTEXITCODE -ne 0) { exit 1 }
& $java -cp out com.airtribe.meditrack.test.TestRunner
exit $LASTEXITCODE
