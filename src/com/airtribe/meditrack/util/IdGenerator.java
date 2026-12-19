package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * LAZY Singleton (double-checked locking): the instance is created on the first getInstance() call.
 * volatile + synchronized make creation safe across threads; AtomicInteger counters make id generation thread-safe.
 */
public final class IdGenerator {

    private static volatile IdGenerator instance;

    private final AtomicInteger patientCounter = new AtomicInteger(1000);
    private final AtomicInteger doctorCounter = new AtomicInteger(5000);
    private final AtomicInteger appointmentCounter = new AtomicInteger(9000);
    private final AtomicInteger billCounter = new AtomicInteger(20000);

    private IdGenerator() {
    }

    /** Returns the instance. */
    public static IdGenerator getInstance() {
        if (instance == null) {                       // 1st check: no locking once created
            synchronized (IdGenerator.class) {
                if (instance == null) {               // 2nd check: only one thread creates it
                    instance = new IdGenerator();
                }
            }
        }
        return instance;
    }

    public int nextPatientId() { return patientCounter.incrementAndGet(); }
    public int nextDoctorId() { return doctorCounter.incrementAndGet(); }
    public int nextAppointmentId() { return appointmentCounter.incrementAndGet(); }
    public int nextBillId() { return billCounter.incrementAndGet(); }

    /** For loading persisted data later: make sure new ids never collide with loaded ones. */
    public void ensureAtLeastPatient(int id) { patientCounter.accumulateAndGet(id, Math::max); }
    public void ensureAtLeastDoctor(int id) { doctorCounter.accumulateAndGet(id, Math::max); }
    public void ensureAtLeastAppointment(int id) { appointmentCounter.accumulateAndGet(id, Math::max); }
}
