package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** CRUD and search for doctors. */
public class DoctorService {

    /** Ready-made comparators for sorted listings. */
    public static final Comparator<Doctor> BY_FEE = Comparator.comparingDouble(Doctor::getConsultationFee);
    public static final Comparator<Doctor> BY_NAME = Comparator.comparing(d -> d.getName().toLowerCase());

    private final DataStore<Doctor> store = new DataStore<>();

    public Doctor addDoctor(Doctor doctor) throws InvalidDataException {
        store.add(doctor);
        return doctor;
    }

    /** Returns the doctor. */
    public Doctor getDoctor(int id) throws InvalidDataException {
        return store.get(id).orElseThrow(() -> new InvalidDataException("Doctor not found: " + id));
    }

    /** Returns all doctors. */
    public List<Doctor> getAllDoctors() {
        return store.getAll();
    }

    /** All doctors sorted with the given comparator, e.g. {@link #BY_FEE} or {@link #BY_NAME}. */
    public List<Doctor> getAllDoctors(Comparator<Doctor> order) {
        List<Doctor> sorted = new ArrayList<>(store.getAll());
        sorted.sort(order);
        return sorted;
    }

    /** Average consultation fee over all doctors (0 when there are none). */
    public double getAverageFee() {
        if (store.size() == 0) {
            return 0;
        }
        double total = 0;
        for (Doctor d : store) {
            total += d.getConsultationFee();
        }
        return total / store.size();
    }

    /** All-or-nothing update, same approach as {@link PatientService#updatePatient}. */
    public Doctor updateDoctor(int id, String name, int age, String phone, String email,
                               Specialization specialization, double fee) throws InvalidDataException {
        Doctor original = getDoctor(id);
        apply(original.clone(), name, age, phone, email, specialization, fee);
        apply(original, name, age, phone, email, specialization, fee);
        return original;
    }

    private void apply(Doctor d, String name, int age, String phone, String email,
                       Specialization specialization, double fee) throws InvalidDataException {
        d.setName(name);
        d.setAge(age);
        d.setPhone(phone);
        d.setEmail(email);
        d.setSpecialization(specialization);
        d.setConsultationFee(fee);
    }

    /** Sets the availability. */
    public void setAvailability(int id, boolean available) throws InvalidDataException {
        getDoctor(id).setAvailable(available);
    }

    public void removeDoctor(int id) throws InvalidDataException {
        if (!store.remove(id)) {
            throw new InvalidDataException("Doctor not found: " + id);
        }
    }

    // ---------- Search ----------
    public List<Doctor> searchBySpecialization(Specialization specialization) {
        return store.find(d -> d.getSpecialization() == specialization);
    }

    /** Free-text search using the Searchable default method (name or specialization). */
    public List<Doctor> search(String keyword) {
        return store.find(d -> d.matches(keyword));
    }

    /** Returns the available doctors. */
    public List<Doctor> getAvailableDoctors() {
        return store.find(Doctor::isAvailable);
    }
}
