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

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    public String getClinicName() { return clinicName; }
    public int getWorkDayStartHour() { return workDayStartHour; }
    public int getWorkDayEndHour() { return workDayEndHour; }
    public int getSlotMinutes() { return slotMinutes; }
    public int getReminderWindowHours() { return reminderWindowHours; }
    public int getReminderCheckSeconds() { return reminderCheckSeconds; }
}
