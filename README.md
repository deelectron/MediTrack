# MediTrack

Console-based clinic management system (Airtribe Java assignment).

## Build & run (PowerShell)
```powershell
.\scripts\build.ps1
.\scripts\run.ps1            # normal start
.\scripts\run.ps1 --loadData # load persisted data (Phase 6)
```
Requires JDK 17+ (`JAVA_HOME` is used if set). See [docs/Setup_Instructions.md](docs/Setup_Instructions.md).

## Layout
```
src/com/airtribe/meditrack/
  entity/      domain model + enums
  service/     business logic
  util/        Validator, DateUtil, CSVUtil, IdGenerator, DataStore<T>
  exception/   custom exceptions
  interfaces/  Searchable, Payable  (`interface` is a reserved keyword, so it cannot be a package name)
  constants/   Constants
  test/        TestRunner (manual tests)
docs/          Setup_Instructions.md, JVM_Report.md
data/          persisted CSV / serialized data
scripts/       build.ps1, run.ps1
```

## Features
- **Menu-driven console UI** (`Main.java`): patients, doctors, appointments, billing, AI assistant, search, demos.
  Use *7 > 1* to load sample data.
- **Design patterns (Bonus B)**
  - Singleton: `AppConfig` (eager, static block) and `IdGenerator` (lazy, double-checked locking)
  - Factory: `BillFactory` creates `Bill` / `EmergencyBill` / `InsuranceBill` from a `BillType`
  - Strategy: `BillingStrategy` implementations (standard, emergency, insurance) used by `BillingService`
  - Observer: `AppointmentObserver` / `ConsoleNotifier`; `ReminderScheduler` (`Timer` + `TimerTask`) publishes REMINDER events
- **AI feature (Bonus C)**: `AIHelper` - rule-based symptom -> specialization ranking, doctor recommendation, and free-slot suggestion
  (clinic hours and slot length come from `AppConfig`).
- Not implemented: File I/O persistence (Bonus A), so `--loadData` only prints a notice.

## Where to find the Java-basics evidence (assignment section 2)
| Topic | Where |
|---|---|
| Access modifiers | `private` fields + `public` getters/setters in `Person`/`Patient`/`Doctor`; `protected` constructors in `MedicalEntity`/`Person`; `protected` hooks `calculateSubtotal()`/`getBillType()` in `Bill`; private constructors in `IdGenerator`/`AppConfig`/utility classes |
| Static vs instance | static: `Constants`, counters/instance in `IdGenerator`, `AppConfig.INSTANCE`; instance: every entity field |
| Static blocks | `Constants`, `AppConfig`, `AIHelper` (rule table) |
| Primitive types | `int`, `long`, `double`, `boolean` throughout (ages, fees, flags, sums) |
| Casting - narrowing | `Constants.TAX_PERCENT` (`long` -> `int`); `InsuranceBill.getBillType()` (`double` -> `int`) |
| Casting - widening / int-division pitfall | `PatientService.getAverageAge()` (`int` -> `long`, `(double) total / size`); `Payable.round2()` (`long` -> `double`) |
| Variable scope | local scope in each method; block-scoped loop variables in `AIHelper.suggestSlots`; class-level static vs instance state above |
