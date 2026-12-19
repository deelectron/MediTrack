package com.airtribe.meditrack.util;

/**
 * EAGER Singleton: the single instance is created when the class is loaded (thread-safe by class-loading rules).
 * Holds application-wide settings, initialized in a static block.
 */
public final class AppConfig {

    private static final AppConfig INSTANCE;

    static {
        INSTANCE = new AppConfig("MediTrack Clinic", 9, 17, 30, 24, 30);
    }

    private final String clinicName;
    private final int workDayStartHour;
    private final int workDayEndHour;
    private final int slotMinutes;
    private final int reminderWindowHours;
    private final int reminderCheckSeconds;

    private AppConfig(String clinicName, int start, int end, int slotMinutes, int reminderWindowHours,
                      int reminderCheckSeconds) {
        this.clinicName = clinicName;
        this.workDayStartHour = start;
        this.workDayEndHour = end;
        this.slotMinutes = slotMinutes;
        this.reminderWindowHours = reminderWindowHours;
        this.reminderCheckSeconds = reminderCheckSeconds;
    }

    /** Returns the instance. */
    public static AppConfig getInstance() {
        return INSTANCE;
    }

    /** Returns the clinic name. */
    public String getClinicName() { return clinicName; }
    /** Returns the work day start hour. */
    public int getWorkDayStartHour() { return workDayStartHour; }
    /** Returns the work day end hour. */
    public int getWorkDayEndHour() { return workDayEndHour; }
    /** Returns the slot minutes. */
    public int getSlotMinutes() { return slotMinutes; }
    /** Returns the reminder window hours. */
    public int getReminderWindowHours() { return reminderWindowHours; }
    /** Returns the reminder check seconds. */
    public int getReminderCheckSeconds() { return reminderCheckSeconds; }
}
