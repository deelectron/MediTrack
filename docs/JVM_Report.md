# JVM Report

## Overview
Java source (`.java`) is compiled by `javac` into platform-neutral **bytecode** (`.class`).
The **Java Virtual Machine** loads that bytecode and executes it.

```
Hello.java --javac--> Hello.class --> [ Class Loader -> Runtime Data Areas -> Execution Engine ] --> OS/hardware
```

## 1. Class Loader Subsystem
Loads, links and initializes classes on demand (lazily, on first use).

- **Loading** — reads the `.class` bytes. Three built-in loaders form a hierarchy:
  - *Bootstrap* — loads core classes (`java.lang.*`); written in native code.
  - *Platform (Extension)* — loads platform modules.
  - *Application (System)* — loads classes from the classpath (our `out/` folder).
- **Delegation model** — a loader asks its parent first; it loads the class itself only if the parent cannot. This prevents user code from replacing `java.lang.String`.
- **Linking** — *verify* (bytecode is safe/valid), *prepare* (allocate static fields with default values), *resolve* (symbolic references → direct references).
- **Initialization** — runs static initializers and static blocks in order. In MediTrack, the `static { }` block in `Constants` and `IdGenerator` runs at this point.

## 2. Runtime Data Areas
| Area | Scope | Holds |
|------|-------|-------|
| **Heap** | shared by all threads | all objects and arrays (e.g. every `Patient`); garbage collected |
| **Method Area** (Metaspace) | shared | class metadata, static variables, constant pool, method bytecode |
| **Stack** (per thread) | per thread | one *frame* per method call: local variables, operand stack, return address |
| **PC Register** | per thread | address of the JVM instruction currently executing |
| **Native Method Stack** | per thread | frames for native (C/C++) methods |

Example: in `new Patient("Asha")`, the reference variable lives in the current stack frame,
the `Patient` object lives on the heap, and the `Patient` class metadata + static counters live in the Method Area.

## 3. Execution Engine
- **Interpreter** — reads bytecode one instruction at a time and executes it. Starts immediately but is slow for repeated code.
- **JIT (Just-In-Time) compiler** — detects *hot spots* (frequently executed methods/loops) and compiles them to native machine code, caching the result. HotSpot uses tiered compilation: **C1** (fast, light optimization) then **C2** (slower, aggressive optimization).
- **Garbage Collector** — reclaims heap memory of unreachable objects (G1 is the default in modern JDKs).

### JIT vs Interpreter
| | Interpreter | JIT compiler |
|---|---|---|
| Startup | fast | slower (compile cost) |
| Peak speed | slow | near-native |
| Used for | cold code, first executions | hot code |
| Output | executes directly | native code cached in code cache |

## 4. Write Once, Run Anywhere (WORA)
`javac` produces bytecode for an abstract machine, not a specific CPU. Each OS/CPU has its own JVM
that translates bytecode to native instructions. The same `.class` file therefore runs on Windows,
Linux or macOS unchanged — only the JVM is platform specific. Limits: native libraries, file-path
separators and other OS-specific behavior can still break portability.

## 5. Observing it in practice
```powershell
javap -c -p -cp out com.airtribe.meditrack.constants.Constants   # view bytecode (incl. static initializer)
java -verbose:class -cp out com.airtribe.meditrack.Main           # watch classes being loaded
java -Xmx256m -Xss512k -cp out com.airtribe.meditrack.Main        # size heap / thread stack
java -XX:+PrintCompilation -cp out com.airtribe.meditrack.Main    # see JIT compilation events
```
