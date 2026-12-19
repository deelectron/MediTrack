# Generates HTML API docs into docs/javadoc (open docs/javadoc/index.html)
$javadoc = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME "bin\javadoc.exe" } else { "javadoc" }
$files = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
& $javadoc -quiet -Xdoclint:all -private -d docs/javadoc -windowtitle "MediTrack API" -doctitle "MediTrack API" $files
