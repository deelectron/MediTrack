package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;

import java.util.List;

/** Generates and stores bills using whichever {@link BillingStrategy} the caller supplies. */
public class BillingService {

    private final AppointmentService appointmentService;
    private final DataStore<Bill> store = new DataStore<>();

    public BillingService(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /** Only CONFIRMED appointments can be billed, and only once. */
    public BillSummary generateBill(int appointmentId, BillingStrategy strategy) throws InvalidDataException {
        Appointment appointment = appointmentService.getAppointment(appointmentId);
        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new InvalidDataException("Only CONFIRMED appointments can be billed (current: "
                    + appointment.getStatus() + ")");
        }
        if (!store.find(b -> b.getAppointmentId() == appointmentId).isEmpty()) {
            throw new InvalidDataException("Appointment " + appointmentId + " is already billed");
        }
        Bill bill = strategy.createBill(appointment);   // strategy decides the bill type
        store.add(bill);
        return bill.generateBill();                      // overridden per bill type
    }

    public void pay(int billId) throws InvalidDataException {
        Bill bill = store.get(billId).orElseThrow(() -> new InvalidDataException("Bill not found: " + billId));
        if (bill.isPaid()) {
            throw new InvalidDataException("Bill " + billId + " is already paid");
        }
        bill.markPaid();
    }

    /** Returns all bills. */
    public List<Bill> getAllBills() {
        return store.getAll();
    }

    public double totalRevenue() {
        double sum = 0;
        for (Bill b : store.find(Bill::isPaid)) {
            sum += b.getTotalPayable();
        }
        return Math.round(sum * 100.0) / 100.0;
    }
}
