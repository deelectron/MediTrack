package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** CRUD and search for patients. */
public class PatientService {

    /** Ready-made comparators for sorted listings. */
    public static final Comparator<Patient> BY_NAME = Comparator.comparing(p -> p.getName().toLowerCase());
    public static final Comparator<Patient> BY_AGE = Comparator.comparingInt(Patient::getAge);

    private final DataStore<Patient> store = new DataStore<>();

    // ---------- Create / Read ----------
    public Patient addPatient(Patient patient) throws InvalidDataException {
        store.add(patient);
        return patient;
    }

    /** Returns the patient. */
    public Patient getPatient(int id) throws InvalidDataException {
        return store.get(id).orElseThrow(() -> new InvalidDataException("Patient not found: " + id));
    }

    /** Returns all patients. */
    public List<Patient> getAllPatients() {
        return store.getAll();
    }

    /** All patients sorted with the given comparator, e.g. {@link #BY_NAME} or {@link #BY_AGE}. */
    public List<Patient> getAllPatients(Comparator<Patient> order) {
        List<Patient> sorted = new ArrayList<>(store.getAll());
        sorted.sort(order);
        return sorted;
    }

    // ---------- Update ----------
    /**
     * All-or-nothing update: the new values are validated on a clone first, so a bad value
     * (e.g. invalid phone) cannot leave the stored patient half-updated. The ORIGINAL object is then updated,
     * so appointments that reference this patient keep seeing the same instance.
     */
    public Patient updatePatient(int id, String name, int age, String phone, String email, String bloodGroup)
            throws InvalidDataException {
        Patient original = getPatient(id);
        apply(original.clone(), name, age, phone, email, bloodGroup);   // dry run - may throw
        apply(original, name, age, phone, email, bloodGroup);           // cannot fail now
        return original;
    }

    private void apply(Patient p, String name, int age, String phone, String email, String bloodGroup)
            throws InvalidDataException {
        p.setName(name);
        p.setAge(age);
        p.setPhone(phone);
        p.setEmail(email);
        p.setBloodGroup(bloodGroup);
    }

    // ---------- Statistics ----------
    /**
     * Average age of all patients. The sum is a long (int values WIDEN to long automatically), and one operand is
     * cast to double BEFORE dividing: without the cast, long / int is integer division and drops the fraction
     * (e.g. 7 / 2 == 3 instead of 3.5).
     */
    public double getAverageAge() {
        if (store.size() == 0) {
            return 0;
        }
        long total = 0;
        for (Patient p : store) {            // DataStore is Iterable
            total += p.getAge();
        }
        return (double) total / store.size();
    }

    // ---------- Delete ----------
    public void removePatient(int id) throws InvalidDataException {
        if (!store.remove(id)) {
            throw new InvalidDataException("Patient not found: " + id);
        }
    }

    // ---------- Search: OVERLOADED by id / name / age ----------
    /** By id (exact). */
    public Optional<Patient> searchPatient(int id) {
        return store.get(id);
    }

    /** By name (case-insensitive, partial match). */
    public List<Patient> searchPatient(String name) {
        if (name == null || name.trim().isEmpty()) {
            return List.of();
        }
        String needle = name.trim().toLowerCase();
        return store.find(p -> p.getName().toLowerCase().contains(needle));
    }

    /** By age range, inclusive. (Two ints, so it does not clash with searchPatient(int id).) */
    public List<Patient> searchPatient(int minAge, int maxAge) {
        return store.find(p -> p.getAge() >= minAge && p.getAge() <= maxAge);
    }
}
