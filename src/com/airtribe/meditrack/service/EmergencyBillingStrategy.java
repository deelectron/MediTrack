package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillType;
import com.airtribe.meditrack.exception.InvalidDataException;

public class EmergencyBillingStrategy implements BillingStrategy {

    @Override
    public Bill createBill(Appointment appointment) throws InvalidDataException {
        return BillFactory.create(BillType.EMERGENCY, appointment);
    }

    @Override
    public String getName() {
        return "Emergency";
    }
}
