package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A patient. Owns a mutable medical-history list, which makes deep vs shallow copy observable. */
public class Patient extends Person implements Searchable, Cloneable {

    private String bloodGroup;
    private List<String> medicalHistory = new ArrayList<>();

    public Patient(int id, String name, int age, String phone, String email, String bloodGroup)
            throws InvalidDataException {
        super(id, name, age, phone, email);
        setBloodGroup(bloodGroup);
    }

    public Patient(String name, int age, String phone, String email, String bloodGroup)
            throws InvalidDataException {
        this(IdGenerator.getInstance().nextPatientId(), name, age, phone, email, bloodGroup);
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    /** Returns the blood group. */
    public String getBloodGroup() {
        return bloodGroup;
    }

    /** Sets the blood group. */
    public void setBloodGroup(String bloodGroup) throws InvalidDataException {
        this.bloodGroup = Validator.requireNonBlank(bloodGroup, "Blood group").toUpperCase();
    }

    /** Read-only view: callers cannot mutate our internal list. */
    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    public void addMedicalRecord(String record) throws InvalidDataException {
        medicalHistory.add(Validator.requireNonBlank(record, "Medical record"));
    }

    @Override
    public String getSearchableText() {
        return getName() + " " + getAge() + " " + bloodGroup;
    }

    @Override
    public String getDisplayInfo() {
        return "Patient #" + getId() + " " + getName() + " (age " + getAge() + ", " + bloodGroup
                + ", " + medicalHistory.size() + " record(s))";
    }

    /** DEEP copy: the history list is duplicated, so changes to the clone never leak into the original. */
    @Override
    public Patient clone() {
        try {
            Patient copy = (Patient) super.clone();
            copy.medicalHistory = new ArrayList<>(this.medicalHistory);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Patient is Cloneable", e);
        }
    }

    /** SHALLOW copy (for demonstration): field-by-field copy, so both objects share ONE history list. */
    public Patient shallowCopy() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Patient is Cloneable", e);
        }
    }
}
