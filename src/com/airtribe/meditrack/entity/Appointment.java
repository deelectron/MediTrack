package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A booking of a patient with a doctor at a given time. Uses {@link AppointmentStatus}. */
public class Appointment extends MedicalEntity implements Cloneable {

    private Patient patient;
    private Doctor doctor;
    private LocalDateTime dateTime;
    private AppointmentStatus status;
    private List<String> notes = new ArrayList<>();

    /** Loading constructor: explicit id and status, no "must be in the future" rule for stored history. */
    public Appointment(int id, Patient patient, Doctor doctor, LocalDateTime dateTime, AppointmentStatus status)
            throws InvalidDataException {
        super(id);
        this.patient = Validator.requireNonNull(patient, "Patient");
        this.doctor = Validator.requireNonNull(doctor, "Doctor");
        this.dateTime = Validator.requireNonNull(dateTime, "Appointment time");
        this.status = Validator.requireNonNull(status, "Status");
    }

    /** New booking: generated id, must be in the future, starts PENDING. */
    public Appointment(Patient patient, Doctor doctor, LocalDateTime dateTime) throws InvalidDataException {
        this(IdGenerator.getInstance().nextAppointmentId(), patient, doctor, Validator.validateFuture(dateTime),
                AppointmentStatus.PENDING);
    }

    /** Returns the patient. */
    public Patient getPatient() {
        return patient;
    }

    /** Returns the doctor. */
    public Doctor getDoctor() {
        return doctor;
    }

    /** Returns the date time. */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void reschedule(LocalDateTime newTime) throws InvalidDataException {
        if (status == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot reschedule a cancelled appointment");
        }
        this.dateTime = Validator.validateFuture(newTime);
    }

    /** Returns the status. */
    public AppointmentStatus getStatus() {
        return status;
    }

    public void confirm() throws InvalidDataException {
        if (status != AppointmentStatus.PENDING) {
            throw new InvalidDataException("Only PENDING appointments can be confirmed (current: " + status + ")");
        }
        status = AppointmentStatus.CONFIRMED;
    }

    public void cancel() throws InvalidDataException {
        if (status == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Appointment " + getId() + " is already cancelled");
        }
        status = AppointmentStatus.CANCELLED;
    }

    /** Returns the notes. */
    public List<String> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public void addNote(String note) throws InvalidDataException {
        notes.add(Validator.requireNonBlank(note, "Note"));
    }

    @Override
    public String getDisplayInfo() {
        return "Appointment #" + getId() + " " + patient.getName() + " -> Dr. " + doctor.getName()
                + " at " + DateUtil.format(dateTime) + " [" + status + "]";
    }

    /** DEEP copy: patient, doctor and notes are all cloned. */
    @Override
    public Appointment clone() {
        try {
            Appointment copy = (Appointment) super.clone();
            copy.patient = this.patient.clone();
            copy.doctor = this.doctor.clone();
            copy.notes = new ArrayList<>(this.notes);
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Appointment is Cloneable", e);
        }
    }

    /** SHALLOW copy (for demonstration): the copy shares the same Patient, Doctor and notes list. */
    public Appointment shallowCopy() {
        try {
            return (Appointment) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Appointment is Cloneable", e);
        }
    }
}
