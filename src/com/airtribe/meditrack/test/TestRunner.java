package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manual test runner (no framework). Each test is a named lambda; a test passes when it returns normally and
 * fails when it throws. Run with {@code scripts\test.ps1}; the process exit code is 1 when anything fails.
 */
public class TestRunner {

    /** One test body. */
    @FunctionalInterface
    private interface TestCase {
        void run() throws Exception;
    }

    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        System.out.println("=== MediTrack manual tests ===");

        section("Validation");
        test("validator accepts good values", () -> {
            assertEquals(30, Validator.validateAge(30));
            assertEquals("9876543210", Validator.validatePhone(" 9876543210 "));
            assertEquals("a@b.com", Validator.validateEmail("a@b.com"));
        });
        test("validator rejects bad values", () -> {
            assertThrows(InvalidDataException.class, () -> Validator.validateAge(-1));
            assertThrows(InvalidDataException.class, () -> Validator.validateAge(200));
            assertThrows(InvalidDataException.class, () -> Validator.validatePhone("12345"));
            assertThrows(InvalidDataException.class, () -> Validator.validateEmail("not-an-email"));
            assertThrows(InvalidDataException.class, () -> Validator.requireNonBlank("   ", "Name"));
            assertThrows(InvalidDataException.class, () -> Validator.validateNonNegative(-5, "Fee"));
        });
        test("entity setters validate through Validator", () -> {
            Patient p = newPatient("Test One");
            assertThrows(InvalidDataException.class, () -> p.setPhone("abc"));
            assertThrows(InvalidDataException.class, () -> p.setName(""));
            assertEquals("Test One", p.getName());                 // unchanged after failed set
            assertThrows(InvalidDataException.class,
                    () -> new Doctor("Dr X", 40, "9876543210", "x@y.com", null, 100));
        });
        test("DateUtil parses and rejects", () -> {
            assertEquals(LocalDateTime.of(2030, 1, 5, 9, 30), DateUtil.parseDateTime("2030-01-05 09:30"));
            assertThrows(InvalidDataException.class, () -> DateUtil.parseDateTime("05/01/2030"));
        });

        section("OOP: inheritance, polymorphism, abstraction");
        test("Doctor and Patient are Persons / MedicalEntities", () -> {
            Person d = newDoctor("Doc A", Specialization.ENT, 300);
            Person p = newPatient("Pat A");
            assertTrue(d instanceof MedicalEntity && p instanceof MedicalEntity);
            assertEquals("Doctor", d.getRole());                   // dynamic dispatch on abstract method
            assertEquals("Patient", p.getRole());
        });
        test("entity equality is by class and id", () -> {
            Patient a = new Patient(1, "A One", 20, "9876543210", "a@b.com", "A+");
            Patient b = new Patient(1, "Different", 30, "9876543211", "c@d.com", "B+");
            assertEquals(a, b);
            assertEquals(a.hashCode(), b.hashCode());
            Doctor sameId = new Doctor(1, "Doc", 40, "9876543210", "d@e.com", Specialization.ENT, 1);
            assertFalse(a.equals(sameId));
        });
        test("ids are generated", () -> {
            assertTrue(newPatient("P1").getId() != newPatient("P2").getId());
        });

        section("Cloning: deep vs shallow");
        test("Patient deep copy is independent", () -> {
            Patient original = newPatient("Deep Test");
            original.addMedicalRecord("r1");
            Patient copy = original.clone();
            copy.addMedicalRecord("r2");
            assertEquals(1, original.getMedicalHistory().size());
            assertEquals(2, copy.getMedicalHistory().size());
        });
        test("Patient shallow copy shares the history list", () -> {
            Patient original = newPatient("Shallow Test");
            Patient shallow = original.shallowCopy();
            shallow.addMedicalRecord("shared");
            assertEquals(1, original.getMedicalHistory().size());
        });
        test("Appointment deep copy clones nested objects", () -> {
            Appointment a = new Appointment(newPatient("Nested"), newDoctor("Doc N", Specialization.ENT, 100), future(1));
            Appointment deep = a.clone();
            Appointment shallow = a.shallowCopy();
            assertTrue(deep.getPatient() != a.getPatient());
            assertTrue(deep.getDoctor() != a.getDoctor());
            assertEquals(a.getPatient(), deep.getPatient());       // equal by id, different instance
            assertTrue(shallow.getPatient() == a.getPatient());
            deep.addNote("note");
            assertEquals(0, a.getNotes().size());
        });

        section("Immutability: BillSummary");
        test("BillSummary is final with only final fields and no setters", () -> {
            assertTrue(Modifier.isFinal(BillSummary.class.getModifiers()));
            for (Field f : BillSummary.class.getDeclaredFields()) {
                assertTrue(Modifier.isFinal(f.getModifiers()), "field not final: " + f.getName());
            }
            for (Method m : BillSummary.class.getDeclaredMethods()) {
                assertFalse(m.getName().startsWith("set"), "setter found: " + m.getName());
            }
        });

        section("Billing: polymorphism, factory, strategy");
        test("Bill types compute different amounts (dynamic dispatch)", () -> {
            Appointment a = new Appointment(newPatient("Bill P"), newDoctor("Bill D", Specialization.ENT, 1000), future(1));
            Bill standard = new Bill(a);
            Bill emergency = new EmergencyBill(a);
            Bill insurance = new InsuranceBill(a, 60);
            assertEquals(1000.0, standard.generateBill().getSubtotal());
            assertEquals(1500.0, emergency.generateBill().getSubtotal());
            assertEquals(400.0, insurance.generateBill().getSubtotal());
            assertEquals(180.0, standard.generateBill().getTax());       // 18%
            assertEquals(1180.0, standard.generateBill().getTotal());
            assertThrows(InvalidDataException.class, () -> new InsuranceBill(a, 150));
        });
        test("BillFactory returns the right subclass", () -> {
            Appointment a = new Appointment(newPatient("F P"), newDoctor("F D", Specialization.ENT, 100), future(1));
            assertEquals(Bill.class, BillFactory.create(BillType.STANDARD, a).getClass());
            assertEquals(EmergencyBill.class, BillFactory.create(BillType.EMERGENCY, a).getClass());
            assertEquals(InsuranceBill.class, BillFactory.create(BillType.INSURANCE, a, 20).getClass());
        });
        test("only CONFIRMED appointments are billed, once", () -> {
            Fixture f = new Fixture();
            BillingService billing = new BillingService(f.appointments);
            Appointment a = f.appointments.book(f.patient.getId(), f.doctor.getId(), future(2));
            assertThrows(InvalidDataException.class, () -> billing.generateBill(a.getId(), new StandardBillingStrategy()));
            f.appointments.confirm(a.getId());
            BillSummary s = billing.generateBill(a.getId(), new InsuranceBillingStrategy(50));
            assertEquals(250.0, s.getSubtotal());
            assertThrows(InvalidDataException.class, () -> billing.generateBill(a.getId(), new StandardBillingStrategy()));
            billing.pay(billing.getAllBills().get(0).getId());
            assertEquals(295.0, billing.totalRevenue());
        });

        section("Collections, generics, comparators, iterators");
        test("DataStore add / get / remove / duplicate", () -> {
            DataStore<Patient> store = new DataStore<>();
            Patient p = newPatient("Store P");
            store.add(p);
            assertTrue(store.get(p.getId()).isPresent());
            assertThrows(InvalidDataException.class, () -> store.add(p));
            assertTrue(store.remove(p.getId()));
            assertFalse(store.remove(p.getId()));
        });
        test("DataStore iterates a snapshot (safe to modify while looping)", () -> {
            DataStore<Patient> store = new DataStore<>();
            store.add(newPatient("I1"));
            store.add(newPatient("I2"));
            int seen = 0;
            for (Patient p : store) {
                store.remove(p.getId());
                seen++;
            }
            assertEquals(2, seen);
            assertEquals(0, store.size());
        });
        test("overloaded searchPatient by id / name / age", () -> {
            PatientService ps = new PatientService();
            Patient a = ps.addPatient(new Patient("Alice Smith", 25, "9876543210", "a@b.com", "A+"));
            ps.addPatient(new Patient("Bob Brown", 60, "9876543211", "b@b.com", "B+"));
            assertEquals(a, ps.searchPatient(a.getId()).get());
            assertEquals(1, ps.searchPatient("alice").size());
            assertEquals(0, ps.searchPatient("zzz").size());
            assertEquals(1, ps.searchPatient(50, 70).size());
            assertEquals(2, ps.searchPatient(0, 100).size());
        });
        test("comparators sort lists", () -> {
            PatientService ps = new PatientService();
            ps.addPatient(new Patient("Zed", 50, "9876543210", "a@b.com", "A+"));
            ps.addPatient(new Patient("amy", 20, "9876543211", "b@b.com", "B+"));
            assertEquals("amy", ps.getAllPatients(PatientService.BY_NAME).get(0).getName());   // case-insensitive
            assertEquals(20, ps.getAllPatients(PatientService.BY_AGE).get(0).getAge());
            DoctorService ds = new DoctorService();
            ds.addDoctor(newDoctor("Pricey", Specialization.ENT, 900));
            ds.addDoctor(newDoctor("Cheap", Specialization.ENT, 100));
            assertEquals("Cheap", ds.getAllDoctors(DoctorService.BY_FEE).get(0).getName());
            assertEquals(500.0, ds.getAverageFee());
        });
        test("average age uses floating point division", () -> {
            PatientService ps = new PatientService();
            ps.addPatient(new Patient("A A", 7, "9876543210", "a@b.com", "A+"));
            ps.addPatient(new Patient("B B", 0, "9876543211", "b@b.com", "B+"));
            assertEquals(3.5, ps.getAverageAge());                 // would be 3 with integer division
            assertEquals(0.0, new PatientService().getAverageAge());
        });
        test("doctor search by specialization and keyword", () -> {
            DoctorService ds = new DoctorService();
            ds.addDoctor(newDoctor("Heart Doc", Specialization.CARDIOLOGIST, 500));
            ds.addDoctor(newDoctor("Skin Doc", Specialization.DERMATOLOGIST, 400));
            assertEquals(1, ds.searchBySpecialization(Specialization.CARDIOLOGIST).size());
            assertEquals(1, ds.search("derma").size());
            assertEquals(0, ds.search("").size());
        });
        test("failed update leaves the stored patient unchanged", () -> {
            PatientService ps = new PatientService();
            Patient p = ps.addPatient(new Patient("Keep Me", 40, "9876543210", "a@b.com", "A+"));
            assertThrows(InvalidDataException.class,
                    () -> ps.updatePatient(p.getId(), "Changed", 41, "bad", "a@b.com", "A+"));
            assertEquals("Keep Me", p.getName());
            assertEquals(40, p.getAge());
        });

        section("Appointments");
        test("book, confirm, cancel lifecycle with enum status", () -> {
            Fixture f = new Fixture();
            Appointment a = f.appointments.book(f.patient.getId(), f.doctor.getId(), future(2));
            assertEquals(AppointmentStatus.PENDING, a.getStatus());
            f.appointments.confirm(a.getId());
            assertEquals(AppointmentStatus.CONFIRMED, a.getStatus());
            f.appointments.cancel(a.getId());
            assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
            assertThrows(InvalidDataException.class, () -> f.appointments.cancel(a.getId()));
            assertEquals(1, f.appointments.getByStatus(AppointmentStatus.CANCELLED).size());
        });
        test("unknown appointment throws AppointmentNotFoundException", () -> {
            Fixture f = new Fixture();
            assertThrows(AppointmentNotFoundException.class, () -> f.appointments.getAppointment(123456));
        });
        test("past time and doctor conflicts are rejected", () -> {
            Fixture f = new Fixture();
            assertThrows(InvalidDataException.class,
                    () -> f.appointments.book(f.patient.getId(), f.doctor.getId(), LocalDateTime.now().minusHours(1)));
            LocalDateTime t = future(3);
            f.appointments.book(f.patient.getId(), f.doctor.getId(), t);
            assertThrows(InvalidDataException.class,
                    () -> f.appointments.book(f.patient.getId(), f.doctor.getId(), t.plusMinutes(10)));
            f.appointments.book(f.patient.getId(), f.doctor.getId(), t.plusMinutes(30));   // exactly one slot apart
        });
        test("rejected booking does not burn an appointment id", () -> {
            Fixture f = new Fixture();
            LocalDateTime t = future(3);
            Appointment first = f.appointments.book(f.patient.getId(), f.doctor.getId(), t);
            try {
                f.appointments.book(f.patient.getId(), f.doctor.getId(), t);
            } catch (InvalidDataException expected) {
                // conflict
            }
            Appointment next = f.appointments.book(f.patient.getId(), f.doctor.getId(), t.plusHours(2));
            assertEquals(first.getId() + 1, next.getId());
        });
        test("reschedule keeps history via deep-copy snapshots and keeps object identity", () -> {
            Fixture f = new Fixture();
            LocalDateTime t = future(3);
            Appointment a = f.appointments.book(f.patient.getId(), f.doctor.getId(), t);
            f.appointments.reschedule(a.getId(), t.plusHours(4));
            assertEquals(t.plusHours(4), a.getDateTime());
            List<Appointment> history = f.appointments.getHistory(a.getId());
            assertEquals(1, history.size());
            assertEquals(t, history.get(0).getDateTime());
            assertTrue(a.getPatient() == f.patient);               // not detached by the clone
            assertThrows(InvalidDataException.class,
                    () -> f.appointments.reschedule(a.getId(), LocalDateTime.now().minusDays(1)));
            assertEquals(t.plusHours(4), a.getDateTime());         // failed reschedule changed nothing
        });
        test("unavailable doctor cannot be booked", () -> {
            Fixture f = new Fixture();
            f.doctors.setAvailability(f.doctor.getId(), false);
            assertThrows(InvalidDataException.class,
                    () -> f.appointments.book(f.patient.getId(), f.doctor.getId(), future(2)));
        });

        section("Design patterns");
        test("AppConfig and IdGenerator are singletons", () -> {
            assertTrue(AppConfig.getInstance() == AppConfig.getInstance());
            assertTrue(IdGenerator.getInstance() == IdGenerator.getInstance());
        });
        test("IdGenerator is thread-safe (no duplicate ids across threads)", () -> {
            Set<Integer> ids = java.util.Collections.synchronizedSet(new HashSet<>());
            List<Thread> threads = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                Thread th = new Thread(() -> {
                    for (int i = 0; i < 1000; i++) ids.add(IdGenerator.getInstance().nextBillId());
                });
                threads.add(th);
                th.start();
            }
            for (Thread th : threads) th.join();
            assertEquals(8000, ids.size());
        });
        test("observers receive appointment events", () -> {
            Fixture f = new Fixture();
            List<AppointmentEvent> events = new ArrayList<>();
            f.appointments.addObserver((event, appt) -> events.add(event));
            LocalDateTime t = future(3);
            Appointment a = f.appointments.book(f.patient.getId(), f.doctor.getId(), t);
            f.appointments.confirm(a.getId());
            f.appointments.reschedule(a.getId(), t.plusHours(3));
            f.appointments.cancel(a.getId());
            assertEquals(List.of(AppointmentEvent.BOOKED, AppointmentEvent.CONFIRMED,
                    AppointmentEvent.RESCHEDULED, AppointmentEvent.CANCELLED), events);
        });
        test("a failing observer does not break the operation", () -> {
            Fixture f = new Fixture();
            f.appointments.addObserver((event, appt) -> { throw new IllegalStateException("boom"); });
            Appointment a = f.appointments.book(f.patient.getId(), f.doctor.getId(), future(2));
            assertEquals(AppointmentStatus.PENDING, a.getStatus());
        });
        test("reminder is sent once for confirmed appointments inside the window", () -> {
            Fixture f = new Fixture();
            List<AppointmentEvent> events = new ArrayList<>();
            Appointment soon = f.appointments.book(f.patient.getId(), f.doctor.getId(), LocalDateTime.now().plusHours(2));
            f.appointments.confirm(soon.getId());
            f.appointments.book(f.patient.getId(), f.doctor.getId(), LocalDateTime.now().plusDays(5));   // outside window
            f.appointments.addObserver((event, appt) -> events.add(event));
            ReminderScheduler scheduler = new ReminderScheduler(f.appointments, 24, 60);
            assertEquals(1, scheduler.checkNow());
            assertEquals(0, scheduler.checkNow());
            assertEquals(List.of(AppointmentEvent.REMINDER), events);
        });

        section("AI helper");
        test("symptoms map to specializations", () -> {
            assertEquals(Specialization.CARDIOLOGIST, top("severe chest pain and palpitations"));
            assertEquals(Specialization.NEUROLOGIST, top("terrible headache and dizziness"));
            assertEquals(Specialization.DERMATOLOGIST, top("itchy skin rash"));
            assertEquals(Specialization.PEDIATRICIAN, top("my baby needs vaccination"));
            assertEquals(Specialization.GENERAL_PHYSICIAN, top("fever and cough"));
        });
        test("keyword matching avoids false positives and has a fallback", () -> {
            assertEquals(Specialization.CARDIOLOGIST, top("heart racing"));        // 'ear' inside 'heart' must not match ENT
            assertFalse(AIHelper.analyzeSymptoms("heart racing").containsKey(Specialization.ENT));
            assertFalse(AIHelper.analyzeSymptoms("early morning fluid").containsKey(Specialization.ENT));
            assertEquals(Specialization.GENERAL_PHYSICIAN, top("xyzzy"));
            assertEquals(Specialization.GENERAL_PHYSICIAN, top(null));
        });
        test("doctor recommendation skips unavailable doctors and orders by fee", () -> {
            DoctorService ds = new DoctorService();
            Doctor cheap = ds.addDoctor(newDoctor("Cheap Cardio", Specialization.CARDIOLOGIST, 300));
            ds.addDoctor(newDoctor("Pricey Cardio", Specialization.CARDIOLOGIST, 900));
            Doctor off = ds.addDoctor(newDoctor("Off Cardio", Specialization.CARDIOLOGIST, 100));
            ds.setAvailability(off.getId(), false);
            List<Doctor> rec = AIHelper.recommendDoctors("chest pain", ds);
            assertEquals(2, rec.size());
            assertEquals(cheap, rec.get(0));
        });
        test("slot suggestions are future, in clinic hours, and skip booked slots", () -> {
            Fixture f = new Fixture();
            List<LocalDateTime> before = AIHelper.suggestSlots(f.doctor, f.appointments, 5);
            assertEquals(5, before.size());
            AppConfig cfg = AppConfig.getInstance();
            for (LocalDateTime s : before) {
                assertTrue(s.isAfter(LocalDateTime.now()));
                assertTrue(s.getHour() >= cfg.getWorkDayStartHour() && s.getHour() < cfg.getWorkDayEndHour());
                assertTrue(s.getDayOfWeek() != java.time.DayOfWeek.SUNDAY);
            }
            f.appointments.book(f.patient.getId(), f.doctor.getId(), before.get(0));
            List<LocalDateTime> after = AIHelper.suggestSlots(f.doctor, f.appointments, 5);
            assertFalse(after.contains(before.get(0)));
        });

        System.out.println("\n=== " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ================= tiny test framework =================
    private static void section(String name) {
        System.out.println("\n-- " + name);
    }

    private static void test(String name, TestCase body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  FAIL  " + name + "  ->  " + t);
        }
    }

    private static void assertTrue(boolean condition) {
        assertTrue(condition, "expected true");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void assertFalse(boolean condition) {
        assertTrue(!condition, "expected false");
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** Passes when the body throws exactly the given exception type (or a subclass). */
    private static void assertThrows(Class<? extends Throwable> type, TestCase body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    // ================= fixtures =================
    private static Specialization top(String symptoms) {
        Map<Specialization, Integer> ranked = AIHelper.analyzeSymptoms(symptoms);
        return ranked.keySet().iterator().next();
    }

    private static LocalDateTime future(int days) {
        return LocalDateTime.now().plusDays(days).withNano(0);
    }

    private static Patient newPatient(String name) throws InvalidDataException {
        return new Patient(name, 30, "9876543210", "p@test.com", "O+");
    }

    private static Doctor newDoctor(String name, Specialization s, double fee) throws InvalidDataException {
        return new Doctor(name, 40, "9876543210", "d@test.com", s, fee);
    }

    /** Fresh isolated services with one patient and one doctor (fee 500). */
    private static class Fixture {
        final PatientService patients = new PatientService();
        final DoctorService doctors = new DoctorService();
        final AppointmentService appointments = new AppointmentService(patients, doctors);
        final Patient patient;
        final Doctor doctor;

        Fixture() throws InvalidDataException {
            patient = patients.addPatient(newPatient("Fixture Patient"));
            doctor = doctors.addDoctor(newDoctor("Fixture Doctor", Specialization.GENERAL_PHYSICIAN, 500));
        }
    }
}
