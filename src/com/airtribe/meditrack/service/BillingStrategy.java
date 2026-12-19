package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.exception.InvalidDataException;

/** Strategy pattern: each implementation decides which kind of bill an appointment produces. */
public interface BillingStrategy {

    Bill createBill(Appointment appointment) throws InvalidDataException;

    String getName();
}
