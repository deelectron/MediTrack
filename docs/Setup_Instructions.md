# Setup Instructions

## 1. Install the JDK
1. Download JDK 17 or 21 (Oracle JDK or Eclipse Temurin).
2. Run the installer with the default options.
3. Note the install path, e.g. `C:\Program Files\Java\jdk-21`.

> Screenshot: installer finished — `docs/images/01-installer.png`

## 2. Configure environment variables (Windows)
1. Open **Start → "Edit the system environment variables" → Environment Variables**.
2. Add a **System variable** `JAVA_HOME` = `C:\Program Files\Java\jdk-21`.
3. Edit `Path` and add `%JAVA_HOME%\bin` (put it **above** any older Java entry).
4. Open a **new** terminal so the change is picked up.

> Screenshot: environment variables dialog — `docs/images/02-env-vars.png`

## 3. Verify
```powershell
java -version
javac -version
echo $env:JAVA_HOME
```
Both commands must report the same major version. If `java -version` shows an older
version than `javac -version`, an older JRE appears earlier in `Path` (see Troubleshooting).

> Screenshot: version output — `docs/images/03-version.png`

## 4. JDK vs JRE vs JVM
| Term | What it is | Contains |
|------|------------|----------|
| **JVM** | Virtual machine that executes bytecode | class loader, runtime data areas, execution engine |
| **JRE** | Environment needed to *run* Java programs | JVM + core class libraries |
| **JDK** | Everything needed to *develop* Java programs | JRE + `javac`, `javadoc`, `jar`, debugger, etc. |

## 5. Build and run MediTrack
From the project root:
```powershell
.\scripts\build.ps1      # javac --release 17 -d out <all sources>
.\scripts\run.ps1        # java -cp out com.airtribe.meditrack.Main
.\scripts\run.ps1 --loadData
```
Manual equivalent:
```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.airtribe.meditrack.Main
```

> Screenshot: successful run — `docs/images/04-run.png`

## Troubleshooting
- **`java -version` and `javac -version` differ** — an old entry such as
  `C:\Program Files (x86)\Common Files\Oracle\Java\javapath` precedes `%JAVA_HOME%\bin`
  in `Path`. Move `%JAVA_HOME%\bin` to the top. The provided scripts use `JAVA_HOME`
  directly, so they work regardless.
- **`UnsupportedClassVersionError`** — classes were compiled by a newer JDK than the
  `java` that runs them. Use the same JDK for both.
- **`'javac' is not recognized`** — only a JRE is installed, or `Path` is missing `%JAVA_HOME%\bin`.
