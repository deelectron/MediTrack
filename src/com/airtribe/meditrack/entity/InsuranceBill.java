package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;

/** Insurance covers a percentage of the fee; the patient pays the remainder (plus tax on it). */
public class InsuranceBill extends Bill {

    private final double coveragePercent;

    public InsuranceBill(Appointment appointment, double coveragePercent) throws InvalidDataException {
        super(appointment);
        if (Double.isNaN(coveragePercent) || coveragePercent < 0 || coveragePercent > 100) {
            throw new InvalidDataException("Coverage must be between 0 and 100 but was " + coveragePercent);
        }
        this.coveragePercent = coveragePercent;
    }

    @Override
    protected double calculateSubtotal() {
        return Math.round(getBaseAmount() * (1 - coveragePercent / 100.0) * 100.0) / 100.0;
    }

    @Override
    protected String getBillType() {
        return "INSURANCE(" + (int) coveragePercent + "%)";
    }
}
