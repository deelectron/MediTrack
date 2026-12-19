package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;

/** Emergency visits carry a 50% surcharge on the doctor's fee. */
public class EmergencyBill extends Bill {

    private static final double SURCHARGE = 0.5;

    public EmergencyBill(Appointment appointment) throws InvalidDataException {
        super(appointment);
    }

    @Override
    protected double calculateSubtotal() {
        return Math.round(getBaseAmount() * (1 + SURCHARGE) * 100.0) / 100.0;
    }

    @Override
    protected String getBillType() {
        return "EMERGENCY";
    }

    @Override
    public BillSummary generateBill() {
        return super.generateBill();   // same layout, different numbers/type through overridden hooks
    }
}
