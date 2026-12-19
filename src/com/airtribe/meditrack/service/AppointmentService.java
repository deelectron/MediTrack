package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.AppConfig;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.Validator;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/** Create / view / confirm / reschedule / cancel appointments, and notify observers about each change. */
public class AppointmentService {

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DataStore<Appointment> store = new DataStore<>();
    private final List<AppointmentObserver> observers = new CopyOnWriteArrayList<>();

    /** appointmentId -> deep-copy snapshots taken before each change (audit trail). */
    private final Map<Integer, List<Appointment>> history = new HashMap<>();

    public AppointmentService(PatientService patientService, DoctorService doctorService) {
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    // ---------- Observer support ----------
    public void addObserver(AppointmentObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(AppointmentObserver observer) {
        observers.remove(observer);
    }

    /** Sends the event to every observer; a failing observer never breaks the business operation. */
    public void publish(AppointmentEvent event, Appointment appointment) {
        for (AppointmentObserver o : observers) {
            try {
                o.onEvent(event, appointment);
            } catch (RuntimeException e) {
                System.err.println("Observer failed: " + e.getMessage());
            }
        }
    }

    // ---------- Create ----------
    public Appointment book(int patientId, int doctorId, LocalDateTime when) throws InvalidDataException {
        Patient patient = patientService.getPatient(patientId);
        Doctor doctor = doctorService.getDoctor(doctorId);
        if (!doctor.isAvailable()) {
            throw new InvalidDataException("Dr. " + doctor.getName() + " is not available");
        }
        Validator.validateFuture(when);
        ensureNoConflict(doctor, when, -1);                           // checked BEFORE an id is consumed
        Appointment appointment = new Appointment(patient, doctor, when);
        store.add(appointment);
        publish(AppointmentEvent.BOOKED, appointment);
        return appointment;
    }

    // ---------- Read ----------
    /** Returns the appointment. */
    public Appointment getAppointment(int id) {
        return store.get(id).orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    /** Returns all appointments. */
    public List<Appointment> getAllAppointments() {
        return store.getAll();
    }

    /** Returns the by patient. */
    public List<Appointment> getByPatient(int patientId) {
        return store.find(a -> a.getPatient().getId() == patientId);
    }

    /** Returns the by doctor. */
    public List<Appointment> getByDoctor(int doctorId) {
        return store.find(a -> a.getDoctor().getId() == doctorId);
    }

    /** Returns the by status. */
    public List<Appointment> getByStatus(AppointmentStatus status) {
        return store.find(a -> a.getStatus() == status);
    }

    public boolean hasActiveAppointmentsForPatient(int patientId) {
        return getByPatient(patientId).stream().anyMatch(a -> a.getStatus() != AppointmentStatus.CANCELLED);
    }

    public boolean hasActiveAppointmentsForDoctor(int doctorId) {
        return getByDoctor(doctorId).stream().anyMatch(a -> a.getStatus() != AppointmentStatus.CANCELLED);
    }

    /** True if the doctor has no non-cancelled appointment within one slot of the given time. */
    public boolean isSlotFree(Doctor doctor, LocalDateTime when) {
        return findConflict(doctor, when, -1).isEmpty();
    }

    // ---------- Update ----------
    public Appointment confirm(int id) throws InvalidDataException {
        Appointment appointment = getAppointment(id);
        snapshot(appointment);
        appointment.confirm();
        publish(AppointmentEvent.CONFIRMED, appointment);
        return appointment;
    }

    public Appointment cancel(int id) throws InvalidDataException {
        Appointment appointment = getAppointment(id);
        snapshot(appointment);
        appointment.cancel();
        publish(AppointmentEvent.CANCELLED, appointment);
        return appointment;
    }

    /**
     * Reschedules using clone() in two ways:
     *  1. a deep-copy dry run checks the new time is valid and conflict-free before anything is touched;
     *  2. a deep-copy snapshot of the old state is kept in the history.
     * The live appointment is then updated in place, so it keeps pointing at the same Patient/Doctor objects.
     */
    public Appointment reschedule(int id, LocalDateTime newTime) throws InvalidDataException {
        Appointment appointment = getAppointment(id);

        Appointment dryRun = appointment.clone();
        dryRun.reschedule(newTime);                                   // throws if cancelled / not in the future
        ensureNoConflict(appointment.getDoctor(), newTime, id);       // throws if doctor is busy

        snapshot(appointment);
        appointment.reschedule(newTime);
        publish(AppointmentEvent.RESCHEDULED, appointment);
        return appointment;
    }

    // ---------- History ----------
    /** Previous versions of an appointment, oldest first. Each is an independent deep copy. */
    public List<Appointment> getHistory(int id) {
        getAppointment(id);   // throws if unknown
        synchronized (history) {
            return new ArrayList<>(history.getOrDefault(id, List.of()));
        }
    }

    private void snapshot(Appointment appointment) {
        synchronized (history) {
            history.computeIfAbsent(appointment.getId(), k -> new ArrayList<>()).add(appointment.clone());
        }
    }

    private Optional<Appointment> findConflict(Doctor doctor, LocalDateTime when, int ignoreAppointmentId) {
        int slot = AppConfig.getInstance().getSlotMinutes();
        for (Appointment other : getByDoctor(doctor.getId())) {
            if (other.getId() == ignoreAppointmentId || other.getStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }
            if (Math.abs(Duration.between(other.getDateTime(), when).toMinutes()) < slot) {
                return Optional.of(other);
            }
        }
        return Optional.empty();
    }

    private void ensureNoConflict(Doctor doctor, LocalDateTime when, int ignoreAppointmentId)
            throws InvalidDataException {
        Optional<Appointment> conflict = findConflict(doctor, when, ignoreAppointmentId);
        if (conflict.isPresent()) {
            throw new InvalidDataException("Dr. " + doctor.getName() + " already has appointment #"
                    + conflict.get().getId() + " within " + AppConfig.getInstance().getSlotMinutes()
                    + " minutes of that time");
        }
    }
}
