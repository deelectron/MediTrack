package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Console demo of the entity layer: inheritance, polymorphism, cloning, immutability, validation. */
public class EntityDemo {

    public static void run() throws InvalidDataException {
        System.out.println("\n=== Entity demo ===");
        Doctor doc = new Doctor("Meera Rao", 45, "9876543210", "meera@clinic.com", Specialization.CARDIOLOGIST, 800);
        Patient pat = new Patient("Arjun Nair", 30, "9123456780", "arjun@mail.com", "o+");
        pat.addMedicalRecord("Hypertension");

        // dynamic dispatch through the Person / MedicalEntity references
        List<MedicalEntity> all = new ArrayList<>(List.of(doc, pat));
        for (MedicalEntity e : all) {
            System.out.println(e.getDisplayInfo() + "  | role=" + ((Person) e).getRole());
        }

        Appointment appt = new Appointment(pat, doc, LocalDateTime.now().plusDays(2));
        appt.confirm();
        System.out.println(appt);

        // deep vs shallow copy
        Patient deep = pat.clone();
        Patient shallow = pat.shallowCopy();
        deep.addMedicalRecord("added to deep copy");
        System.out.println("After adding to deep copy -> original history: " + pat.getMedicalHistory());
        shallow.addMedicalRecord("added to shallow copy");
        System.out.println("After adding to shallow copy -> original history: " + pat.getMedicalHistory());
        {
            Appointment aDeep = appt.clone();
            Appointment aShallow = appt.shallowCopy();
            System.out.println("Appointment deep copy patient same object? " + (aDeep.getPatient() == appt.getPatient()));
            System.out.println("Appointment shallow copy patient same object? " + (aShallow.getPatient() == appt.getPatient()));
        }

        // bills: overriding + dynamic dispatch
        Bill[] bills = {new Bill(appt), new EmergencyBill(appt), new InsuranceBill(appt, 60)};
        for (Bill b : bills) {
            BillSummary s = b.generateBill();
            System.out.println(s);
        }

        // validation
        try {
            new Patient("", 30, "9123456780", "a@b.com", "A+");
        } catch (InvalidDataException e) {
            System.out.println("Validation OK -> " + e.getMessage());
        }
        try {
            pat.setPhone("123");
        } catch (InvalidDataException e) {
            System.out.println("Validation OK -> " + e.getMessage());
        }
        appt.cancel();
        System.out.println(appt);
    }
}
