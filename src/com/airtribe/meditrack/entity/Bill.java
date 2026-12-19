package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

/**
 * Standard bill. Subclasses override {@link #calculateSubtotal()} and {@link #generateBill()}
 * to change how a bill is computed (polymorphism / dynamic dispatch).
 */
public class Bill extends MedicalEntity implements Payable {

    private final int appointmentId;
    private final String patientName;
    private final String doctorName;
    private final double baseAmount;
    private boolean paid;

    public Bill(Appointment appointment) throws InvalidDataException {
        this(Validator.requireNonNull(appointment, "Appointment").getId(),
                appointment.getPatient().getName(), appointment.getDoctor().getName(),
                appointment.getDoctor().getConsultationFee());
    }

    public Bill(int appointmentId, String patientName, String doctorName, double baseAmount)
            throws InvalidDataException {
        super(IdGenerator.getInstance().nextBillId());
        this.appointmentId = appointmentId;
        this.patientName = Validator.requireNonBlank(patientName, "Patient name");
        this.doctorName = Validator.requireNonBlank(doctorName, "Doctor name");
        this.baseAmount = Validator.validateNonNegative(baseAmount, "Base amount");
    }

    protected double getBaseAmount() {
        return baseAmount;
    }

    /** Returns the appointment id. */
    public int getAppointmentId() {
        return appointmentId;
    }

    /** Returns whether this is paid. */
    public boolean isPaid() {
        return paid;
    }

    public void markPaid() {
        this.paid = true;
    }

    /** Subtotal before tax. Standard bill = the doctor's fee. */
    protected double calculateSubtotal() {
        return baseAmount;
    }

    /** Label shown on the summary. */
    protected String getBillType() {
        return "STANDARD";
    }

    @Override
    public double getAmount() {
        return calculateSubtotal();
    }

    /** Builds an immutable summary of this bill. Subclasses may override to customize it. */
    public BillSummary generateBill() {
        return new BillSummary(getId(), getBillType(), patientName, doctorName,
                getAmount(), getTaxAmount(), getTotalPayable());
    }

    @Override
    public String getDisplayInfo() {
        return "Bill #" + getId() + " (" + getBillType() + ") for appointment " + appointmentId
                + " total " + getTotalPayable() + (paid ? " PAID" : " UNPAID");
    }
}
