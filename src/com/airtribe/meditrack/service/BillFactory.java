package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillType;
import com.airtribe.meditrack.entity.EmergencyBill;
import com.airtribe.meditrack.entity.InsuranceBill;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

/** Factory: callers ask for a {@link BillType} and get the right Bill subclass, without knowing the classes. */
public final class BillFactory {

    private BillFactory() {
    }

    public static Bill create(BillType type, Appointment appointment) throws InvalidDataException {
        return create(type, appointment, 0);
    }

    /** @param coveragePercent only used for INSURANCE bills */
    public static Bill create(BillType type, Appointment appointment, double coveragePercent)
            throws InvalidDataException {
        Validator.requireNonNull(type, "Bill type");
        switch (type) {
            case STANDARD:
                return new Bill(appointment);
            case EMERGENCY:
                return new EmergencyBill(appointment);
            case INSURANCE:
                return new InsuranceBill(appointment, coveragePercent);
            default:
                throw new InvalidDataException("Unsupported bill type: " + type);
        }
    }
}
