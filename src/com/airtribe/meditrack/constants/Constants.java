package com.airtribe.meditrack.constants;

/**
 * Application-wide constants. The static block runs once, when the class is first loaded.
 */
public final class Constants {

    public static final String APP_NAME = "MediTrack";
    public static final String APP_VERSION;

    /** Tax rate applied to bills (18%). */
    public static final double TAX_RATE = 0.18;

    /**
     * Tax as a whole percent for display. Math.round returns a long, so the (int) is an explicit NARROWING cast
     * (long -> int); it is safe here because the value is tiny.
     */
    public static final int TAX_PERCENT = (int) Math.round(TAX_RATE * 100);

    public static final String DATA_DIR = "data";
    public static final String PATIENTS_FILE = DATA_DIR + "/patients.csv";
    public static final String DOCTORS_FILE = DATA_DIR + "/doctors.csv";
    public static final String APPOINTMENTS_FILE = DATA_DIR + "/appointments.csv";

    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 130;

    /** Computed at class-load time by the static initializer below. */
    public static final long STARTUP_TIME_MILLIS;

    static {
        APP_VERSION = "1.0.0";
        STARTUP_TIME_MILLIS = System.currentTimeMillis();
    }

    private Constants() {
        // utility class - no instances
    }
}
