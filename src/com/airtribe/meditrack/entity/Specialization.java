package com.airtribe.meditrack.entity;

/** Medical specializations a doctor can have. */
public enum Specialization {
    GENERAL_PHYSICIAN("General Physician"),
    CARDIOLOGIST("Cardiologist"),
    DERMATOLOGIST("Dermatologist"),
    NEUROLOGIST("Neurologist"),
    ORTHOPEDIC("Orthopedic"),
    PEDIATRICIAN("Pediatrician"),
    ENT("ENT Specialist");

    private final String displayName;

    Specialization(String displayName) {
        this.displayName = displayName;
    }

    /** Returns the display name. */
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
