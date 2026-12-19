package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;

/** Console demo of the service layer. */
public class ServiceDemo {

    public static void run() throws InvalidDataException {
        System.out.println("\n=== Service demo ===");
        PatientService patients = new PatientService();
        DoctorService doctors = new DoctorService();
        AppointmentService appointments = new AppointmentService(patients, doctors);
        BillingService billing = new BillingService(appointments);

        Patient p1 = patients.addPatient(new Patient("Asha Verma", 28, "9000000001", "asha@mail.com", "A+"));
        Patient p2 = patients.addPatient(new Patient("Ashok Rao", 61, "9000000002", "ashok@mail.com", "B-"));
        Doctor d1 = doctors.addDoctor(new Doctor("Meera Rao", 45, "9111111111", "meera@clinic.com", Specialization.CARDIOLOGIST, 800));
        Doctor d2 = doctors.addDoctor(new Doctor("Kiran Shah", 38, "9222222222", "kiran@clinic.com", Specialization.DERMATOLOGIST, 500));

        // overloaded search
        System.out.println("by id   : " + patients.searchPatient(p1.getId()).map(Patient::getName).orElse("none"));
        System.out.println("by name : " + patients.searchPatient("ash"));
        System.out.println("by age  : " + patients.searchPatient(50, 70));
        System.out.println("doctors 'cardio': " + doctors.search("cardio"));
        System.out.println("doctors DERMATOLOGIST: " + doctors.searchBySpecialization(Specialization.DERMATOLOGIST));

        // atomic update
        try {
            patients.updatePatient(p1.getId(), "Asha V", 29, "bad-phone", "asha@mail.com", "A+");
        } catch (InvalidDataException e) {
            System.out.println("update rejected: " + e.getMessage() + " -> name still '" + p1.getName() + "', age " + p1.getAge());
        }
        patients.updatePatient(p1.getId(), "Asha V", 29, "9000000001", "asha@mail.com", "A+");
        System.out.println("update ok: " + p1);

        // appointments
        LocalDateTime t = LocalDateTime.now().plusDays(3).withHour(10).withMinute(0).withSecond(0).withNano(0);
        Appointment a = appointments.book(p1.getId(), d1.getId(), t);
        try {
            appointments.book(p2.getId(), d1.getId(), t.plusMinutes(15));
        } catch (InvalidDataException e) {
            System.out.println("conflict rejected: " + e.getMessage());
        }
        appointments.confirm(a.getId());

        LocalDateTime newTime = t.plusHours(2);
        appointments.reschedule(a.getId(), newTime);
        try {
            appointments.reschedule(a.getId(), LocalDateTime.now().minusDays(1));
        } catch (InvalidDataException e) {
            System.out.println("bad reschedule rejected: " + e.getMessage()
                    + " -> still at " + DateUtil.format(a.getDateTime()));
        }
        System.out.println("now      : " + a);
        System.out.println("history  : ");
        for (Appointment old : appointments.getHistory(a.getId())) {
            System.out.println("   " + old);
        }
        System.out.println("same Patient instance after reschedule? " + (a.getPatient() == p1));

        // billing with strategies
        System.out.println(billing.generateBill(a.getId(), new InsuranceBillingStrategy(50)));
        Appointment b = appointments.book(p2.getId(), d2.getId(), t);
        try {
            billing.generateBill(b.getId(), new StandardBillingStrategy());
        } catch (InvalidDataException e) {
            System.out.println("billing rejected: " + e.getMessage());
        }
        appointments.confirm(b.getId());
        System.out.println(billing.generateBill(b.getId(), new EmergencyBillingStrategy()));
        billing.pay(billing.getAllBills().get(0).getId());
        System.out.println("revenue (paid): " + billing.totalRevenue());

        // cancel + not found
        appointments.cancel(b.getId());
        System.out.println("cancelled: " + b + " | by status CANCELLED: " + appointments.getByStatus(AppointmentStatus.CANCELLED).size());
        try {
            appointments.getAppointment(424242);
        } catch (AppointmentNotFoundException e) {
            System.out.println("not found: " + e.getMessage());
        }
    }
}
