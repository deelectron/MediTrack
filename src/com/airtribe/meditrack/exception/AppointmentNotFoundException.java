package com.airtribe.meditrack.exception;

/** Thrown when an appointment id does not exist (unchecked exception). */
public class AppointmentNotFoundException extends RuntimeException {

    private final int appointmentId;

    public AppointmentNotFoundException(int appointmentId) {
        super("Appointment not found with id: " + appointmentId);
        this.appointmentId = appointmentId;
    }

    /** Returns the appointment id. */
    public int getAppointmentId() {
        return appointmentId;
    }
}
