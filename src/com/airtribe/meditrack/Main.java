package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.test.EntityDemo;
import com.airtribe.meditrack.test.ServiceDemo;
import com.airtribe.meditrack.util.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Entry point: menu-driven console UI for MediTrack. */
public class Main {

    private static final ConsoleInput in = new ConsoleInput();
    private static final AppConfig config = AppConfig.getInstance();

    private static final PatientService patients = new PatientService();
    private static final DoctorService doctors = new DoctorService();
    private static final AppointmentService appointments = new AppointmentService(patients, doctors);
    private static final BillingService billing = new BillingService(appointments);
    private static final ReminderScheduler reminders = new ReminderScheduler(
            appointments, config.getReminderWindowHours(), config.getReminderCheckSeconds());

    private static boolean sampleDataLoaded;

    public static void main(String[] args) {
        System.out.println("=== " + config.getClinicName() + " | " + Constants.APP_NAME + " v"
                + Constants.APP_VERSION + " (tax " + Constants.TAX_PERCENT + "%) ===");
        for (String arg : args) {
            if ("--loadData".equals(arg)) {
                System.out.println("Note: --loadData needs the File I/O feature, which is not implemented. "
                        + "Use menu 7 > 1 to load sample data instead.");
            }
        }

        appointments.addObserver(new ConsoleNotifier());   // Observer pattern: console notifications
        reminders.start();                                  // background TimerTask

        try {
            mainMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        } finally {
            reminders.stop();
        }
    }

    // ================= menus =================
    private static void mainMenu() {
        while (true) {
            System.out.println("\n----- MAIN MENU -----");
            System.out.println("1. Patients\n2. Doctors\n3. Appointments\n4. Billing\n"
                    + "5. AI assistant\n6. Search\n7. Demos & sample data\n0. Exit");
            int choice = in.readInt("Choice", 0, 7);
            if (choice == 0) {
                System.out.println("Goodbye!");
                return;
            }
            try {
                switch (choice) {
                    case 1: patientMenu(); break;
                    case 2: doctorMenu(); break;
                    case 3: appointmentMenu(); break;
                    case 4: billingMenu(); break;
                    case 5: aiMenu(); break;
                    case 6: searchMenu(); break;
                    case 7: demoMenu(); break;
                    default: break;
                }
            } catch (InvalidDataException | AppointmentNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ---------- patients ----------
    private static void patientMenu() throws InvalidDataException {
        System.out.println("\n-- Patients --\n1. Add\n2. List\n3. View\n4. Update\n5. Delete\n6. Average age\n0. Back");
        switch (in.readInt("Choice", 0, 6)) {
            case 6:
                System.out.printf("Average patient age: %.1f%n", patients.getAverageAge());
                break;
            case 1: {
                String name = in.read("Name", s -> Validator.requireNonBlank(s, "Name"));
                int age = in.read("Age", s -> Validator.validateAge(ConsoleInput.toInt(s)));
                String phone = in.read("Phone (10 digits)", Validator::validatePhone);
                String email = in.read("Email", Validator::validateEmail);
                String blood = in.read("Blood group", s -> Validator.requireNonBlank(s, "Blood group"));
                Patient p = patients.addPatient(new Patient(name, age, phone, email, blood));
                System.out.println("Added: " + p);
                break;
            }
            case 2: {
                System.out.println("Sort by: 1. Id  2. Name  3. Age");
                int sort = in.readInt("Sort", 1, 3);
                printAll(sort == 2 ? patients.getAllPatients(PatientService.BY_NAME)
                        : sort == 3 ? patients.getAllPatients(PatientService.BY_AGE)
                        : patients.getAllPatients(), "No patients yet.");
                break;
            }
            case 3: {
                Patient p = patients.getPatient(in.readInt("Patient id", 0, Integer.MAX_VALUE));
                System.out.println(p + "\n  phone " + p.getPhone() + ", email " + p.getEmail()
                        + "\n  history: " + p.getMedicalHistory());
                if (in.confirm("Add a medical record?")) {
                    p.addMedicalRecord(in.read("Record", s -> Validator.requireNonBlank(s, "Record")));
                }
                break;
            }
            case 4: {
                Patient p = patients.getPatient(in.readInt("Patient id", 0, Integer.MAX_VALUE));
                System.out.println("Press Enter to keep the current value.");
                String name = in.read("Name", p.getName(), s -> Validator.requireNonBlank(s, "Name"));
                int age = in.read("Age", String.valueOf(p.getAge()), s -> Validator.validateAge(ConsoleInput.toInt(s)));
                String phone = in.read("Phone", p.getPhone(), Validator::validatePhone);
                String email = in.read("Email", p.getEmail(), Validator::validateEmail);
                String blood = in.read("Blood group", p.getBloodGroup(), s -> Validator.requireNonBlank(s, "Blood group"));
                System.out.println("Updated: " + patients.updatePatient(p.getId(), name, age, phone, email, blood));
                break;
            }
            case 5: {
                int id = in.readInt("Patient id", 0, Integer.MAX_VALUE);
                patients.getPatient(id);
                if (appointments.hasActiveAppointmentsForPatient(id)) {
                    throw new InvalidDataException("Patient has active appointments; cancel them first");
                }
                if (in.confirm("Delete patient " + id + "?")) {
                    patients.removePatient(id);
                    System.out.println("Deleted.");
                }
                break;
            }
            default:
        }
    }

    // ---------- doctors ----------
    private static void doctorMenu() throws InvalidDataException {
        System.out.println("\n-- Doctors --\n1. Add\n2. List\n3. Update\n4. Delete\n5. Toggle availability\n0. Back");
        switch (in.readInt("Choice", 0, 5)) {
            case 1: {
                String name = in.read("Name", s -> Validator.requireNonBlank(s, "Name"));
                int age = in.read("Age", s -> Validator.validateAge(ConsoleInput.toInt(s)));
                String phone = in.read("Phone (10 digits)", Validator::validatePhone);
                String email = in.read("Email", Validator::validateEmail);
                Specialization spec = in.readEnum("Specialization", Specialization.values());
                double fee = in.readDouble("Consultation fee", 0, 1_000_000);
                System.out.println("Added: " + doctors.addDoctor(new Doctor(name, age, phone, email, spec, fee)));
                break;
            }
            case 2: {
                System.out.println("Sort by: 1. Id  2. Name  3. Fee");
                int sort = in.readInt("Sort", 1, 3);
                printAll(sort == 2 ? doctors.getAllDoctors(DoctorService.BY_NAME)
                        : sort == 3 ? doctors.getAllDoctors(DoctorService.BY_FEE)
                        : doctors.getAllDoctors(), "No doctors yet.");
                System.out.printf("Average fee: %.2f%n", doctors.getAverageFee());
                break;
            }
            case 3: {
                Doctor d = doctors.getDoctor(in.readInt("Doctor id", 0, Integer.MAX_VALUE));
                System.out.println("Press Enter to keep the current value (specialization and fee are re-asked).");
                String name = in.read("Name", d.getName(), s -> Validator.requireNonBlank(s, "Name"));
                int age = in.read("Age", String.valueOf(d.getAge()), s -> Validator.validateAge(ConsoleInput.toInt(s)));
                String phone = in.read("Phone", d.getPhone(), Validator::validatePhone);
                String email = in.read("Email", d.getEmail(), Validator::validateEmail);
                Specialization spec = in.readEnum("Specialization", Specialization.values());
                double fee = in.readDouble("Consultation fee", 0, 1_000_000);
                System.out.println("Updated: " + doctors.updateDoctor(d.getId(), name, age, phone, email, spec, fee));
                break;
            }
            case 4: {
                int id = in.readInt("Doctor id", 0, Integer.MAX_VALUE);
                doctors.getDoctor(id);
                if (appointments.hasActiveAppointmentsForDoctor(id)) {
                    throw new InvalidDataException("Doctor has active appointments; cancel them first");
                }
                if (in.confirm("Delete doctor " + id + "?")) {
                    doctors.removeDoctor(id);
                    System.out.println("Deleted.");
                }
                break;
            }
            case 5: {
                Doctor d = doctors.getDoctor(in.readInt("Doctor id", 0, Integer.MAX_VALUE));
                doctors.setAvailability(d.getId(), !d.isAvailable());
                System.out.println(d);
                break;
            }
            default:
        }
    }

    // ---------- appointments ----------
    private static void appointmentMenu() throws InvalidDataException {
        System.out.println("\n-- Appointments --\n1. Book\n2. View all\n3. View by patient\n4. View by doctor\n"
                + "5. Confirm\n6. Reschedule\n7. Cancel\n8. History of one appointment\n0. Back");
        switch (in.readInt("Choice", 0, 8)) {
            case 1: {
                int pid = in.readInt("Patient id", 0, Integer.MAX_VALUE);
                int did = in.readInt("Doctor id", 0, Integer.MAX_VALUE);
                System.out.println("Booked: " + appointments.book(pid, did, in.readDateTime("Date & time")));
                break;
            }
            case 2: printAll(appointments.getAllAppointments(), "No appointments yet."); break;
            case 3: printAll(appointments.getByPatient(in.readInt("Patient id", 0, Integer.MAX_VALUE)), "None."); break;
            case 4: printAll(appointments.getByDoctor(in.readInt("Doctor id", 0, Integer.MAX_VALUE)), "None."); break;
            case 5: appointments.confirm(in.readInt("Appointment id", 0, Integer.MAX_VALUE)); break;
            case 6: {
                int id = in.readInt("Appointment id", 0, Integer.MAX_VALUE);
                System.out.println("Rescheduled: " + appointments.reschedule(id, in.readDateTime("New date & time")));
                break;
            }
            case 7: appointments.cancel(in.readInt("Appointment id", 0, Integer.MAX_VALUE)); break;
            case 8:
                printAll(appointments.getHistory(in.readInt("Appointment id", 0, Integer.MAX_VALUE)),
                        "No earlier versions.");
                break;
            default:
        }
    }

    // ---------- billing ----------
    private static void billingMenu() throws InvalidDataException {
        System.out.println("\n-- Billing --\n1. Generate bill\n2. Pay bill\n3. List bills\n4. Revenue (paid)\n0. Back");
        switch (in.readInt("Choice", 0, 4)) {
            case 1: {
                int id = in.readInt("Appointment id", 0, Integer.MAX_VALUE);
                BillType type = in.readEnum("Bill type", BillType.values());
                BillingStrategy strategy;
                switch (type) {
                    case EMERGENCY: strategy = new EmergencyBillingStrategy(); break;
                    case INSURANCE:
                        strategy = new InsuranceBillingStrategy(in.readDouble("Insurance coverage %", 0, 100));
                        break;
                    default: strategy = new StandardBillingStrategy();
                }
                System.out.println("Strategy: " + strategy.getName());
                System.out.println(billing.generateBill(id, strategy));
                break;
            }
            case 2: billing.pay(in.readInt("Bill id", 0, Integer.MAX_VALUE)); System.out.println("Paid."); break;
            case 3: printAll(billing.getAllBills(), "No bills yet."); break;
            case 4: System.out.println("Revenue from paid bills: " + billing.totalRevenue()); break;
            default:
        }
    }

    // ---------- AI ----------
    private static void aiMenu() throws InvalidDataException {
        System.out.println("\n-- AI assistant (rule-based) --\n1. Recommend doctor from symptoms\n"
                + "2. Suggest free slots for a doctor\n0. Back");
        switch (in.readInt("Choice", 0, 2)) {
            case 1: {
                String symptoms = in.read("Describe symptoms", s -> Validator.requireNonBlank(s, "Symptoms"));
                Map<Specialization, Integer> analysis = AIHelper.analyzeSymptoms(symptoms);
                System.out.println("Likely specialization(s) (keyword matches): " + analysis);
                List<Doctor> recommended = AIHelper.recommendDoctors(symptoms, doctors);
                if (recommended.isEmpty()) {
                    System.out.println("No available doctor registered for those specializations.");
                } else {
                    System.out.println("Recommended doctors:");
                    printAll(recommended, "");
                    if (in.confirm("See free slots for " + recommended.get(0).getName() + "?")) {
                        slotsAndBooking(recommended.get(0));
                    }
                }
                break;
            }
            case 2:
                slotsAndBooking(doctors.getDoctor(in.readInt("Doctor id", 0, Integer.MAX_VALUE)));
                break;
            default:
        }
    }

    private static void slotsAndBooking(Doctor doctor) throws InvalidDataException {
        List<LocalDateTime> slots = AIHelper.suggestSlots(doctor, appointments, 5);
        if (slots.isEmpty()) {
            System.out.println("No free slots in the next 3 weeks.");
            return;
        }
        System.out.println("Next free slots for Dr. " + doctor.getName() + ":");
        for (int i = 0; i < slots.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + DateUtil.format(slots.get(i)));
        }
        int pick = in.readInt("Book slot number (0 = none)", 0, slots.size());
        if (pick > 0) {
            int pid = in.readInt("Patient id", 0, Integer.MAX_VALUE);
            System.out.println("Booked: " + appointments.book(pid, doctor.getId(), slots.get(pick - 1)));
        }
    }

    // ---------- search ----------
    private static void searchMenu() {
        System.out.println("\n-- Search --\n1. Patient by id\n2. Patient by name\n3. Patient by age range\n"
                + "4. Doctor by specialization\n5. Doctor by keyword\n0. Back");
        switch (in.readInt("Choice", 0, 5)) {
            case 1:
                System.out.println(patients.searchPatient(in.readInt("Id", 0, Integer.MAX_VALUE))
                        .map(Object::toString).orElse("Not found."));
                break;
            case 2: printAll(patients.searchPatient(in.readLine("Name contains: ")), "No match."); break;
            case 3: {
                int min = in.readInt("Min age", 0, Constants.MAX_AGE);
                int max = in.readInt("Max age", min, Constants.MAX_AGE);
                printAll(patients.searchPatient(min, max), "No match.");
                break;
            }
            case 4:
                printAll(doctors.searchBySpecialization(in.readEnum("Specialization", Specialization.values())), "No match.");
                break;
            case 5: printAll(doctors.search(in.readLine("Keyword: ")), "No match."); break;
            default:
        }
    }

    // ---------- demos ----------
    private static void demoMenu() throws InvalidDataException {
        System.out.println("\n-- Demos --\n1. Load sample data\n2. OOP demo (clone, polymorphism, bills)\n"
                + "3. Service demo (isolated data)\n4. Check reminders now\n0. Back");
        switch (in.readInt("Choice", 0, 4)) {
            case 1: loadSampleData(); break;
            case 2: EntityDemo.run(); break;
            case 3: ServiceDemo.run(); break;
            case 4: System.out.println(reminders.checkNow() + " reminder(s) sent."); break;
            default:
        }
    }

    private static void loadSampleData() throws InvalidDataException {
        if (sampleDataLoaded) {
            System.out.println("Sample data already loaded.");
            return;
        }
        sampleDataLoaded = true;
        Patient p1 = patients.addPatient(new Patient("Asha Verma", 28, "9000000001", "asha@mail.com", "A+"));
        Patient p2 = patients.addPatient(new Patient("Ashok Rao", 61, "9000000002", "ashok@mail.com", "B-"));
        patients.addPatient(new Patient("Riya Sen", 7, "9000000003", "riya@mail.com", "O+"));
        Doctor d1 = doctors.addDoctor(new Doctor("Meera Rao", 45, "9111111111", "meera@clinic.com", Specialization.CARDIOLOGIST, 800));
        doctors.addDoctor(new Doctor("Kiran Shah", 38, "9222222222", "kiran@clinic.com", Specialization.DERMATOLOGIST, 500));
        doctors.addDoctor(new Doctor("Nina Paul", 50, "9333333333", "nina@clinic.com", Specialization.GENERAL_PHYSICIAN, 300));
        doctors.addDoctor(new Doctor("Vikram Iyer", 42, "9444444444", "vikram@clinic.com", Specialization.NEUROLOGIST, 900));
        doctors.addDoctor(new Doctor("Sana Khan", 36, "9555555555", "sana@clinic.com", Specialization.PEDIATRICIAN, 400));

        // one appointment inside the reminder window, one next week
        Appointment soon = appointments.book(p1.getId(), d1.getId(), LocalDateTime.now().plusHours(3).withSecond(0).withNano(0));
        appointments.confirm(soon.getId());
        appointments.book(p2.getId(), d1.getId(), LocalDateTime.now().plusDays(7).withHour(11).withMinute(0).withSecond(0).withNano(0));
        System.out.println("Loaded 3 patients, 5 doctors, 2 appointments. Try menu 7 > 4 to trigger the reminder.");
    }

    private static void printAll(List<?> items, String emptyMessage) {
        if (items.isEmpty()) {
            if (!emptyMessage.isEmpty()) System.out.println(emptyMessage);
            return;
        }
        for (Object o : items) {
            System.out.println("  " + o);
        }
    }
}
