# Runs the app. Extra args are passed through, e.g. .\scripts\run.ps1 --loadData
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\java.exe" } else { "java" }
& $java -cp out com.airtribe.meditrack.Main @args
