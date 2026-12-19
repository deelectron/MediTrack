package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillType;
import com.airtribe.meditrack.exception.InvalidDataException;

public class InsuranceBillingStrategy implements BillingStrategy {

    private final double coveragePercent;

    public InsuranceBillingStrategy(double coveragePercent) {
        this.coveragePercent = coveragePercent;
    }

    @Override
    public Bill createBill(Appointment appointment) throws InvalidDataException {
        return BillFactory.create(BillType.INSURANCE, appointment, coveragePercent);
    }

    @Override
    public String getName() {
        return "Insurance (" + (int) coveragePercent + "%)";
    }
}
