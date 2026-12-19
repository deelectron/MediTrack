package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

public class Doctor extends Person implements Searchable, Cloneable {

    private Specialization specialization;
    private double consultationFee;
    private boolean available = true;

    /** Constructor used when loading existing data (explicit id). */
    public Doctor(int id, String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee) throws InvalidDataException {
        super(id, name, age, phone, email);
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
    }

    /** Constructor for new doctors: chains to the one above with a generated id. */
    public Doctor(String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee) throws InvalidDataException {
        this(IdGenerator.getInstance().nextDoctorId(), name, age, phone, email, specialization, consultationFee);
    }

    @Override
    public String getRole() {
        return "Doctor";
    }

    /** Returns the specialization. */
    public Specialization getSpecialization() {
        return specialization;
    }

    /** Sets the specialization. */
    public void setSpecialization(Specialization specialization) throws InvalidDataException {
        this.specialization = Validator.requireNonNull(specialization, "Specialization");
    }

    /** Returns the consultation fee. */
    public double getConsultationFee() {
        return consultationFee;
    }

    /** Sets the consultation fee. */
    public void setConsultationFee(double consultationFee) throws InvalidDataException {
        this.consultationFee = Validator.validateNonNegative(consultationFee, "Consultation fee");
    }

    /** Returns whether this is available. */
    public boolean isAvailable() {
        return available;
    }

    /** Sets the available. */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String getSearchableText() {
        return getName() + " " + specialization.name() + " " + specialization.getDisplayName();
    }

    @Override
    public String getDisplayInfo() {
        return "Dr. " + getName() + " [#" + getId() + ", " + specialization
                + ", fee " + consultationFee + (available ? "" : ", unavailable") + "]";
    }

    /** All fields are primitives, enums or Strings (immutable), so a field copy is already a full copy. */
    @Override
    public Doctor clone() {
        try {
            return (Doctor) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Doctor is Cloneable", e);
        }
    }
}
