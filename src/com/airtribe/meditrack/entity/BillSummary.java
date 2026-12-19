package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;

/**
 * Immutable snapshot of a bill. final class (no subclass can add mutability), final fields,
 * no setters, and only immutable field types (String, primitives, LocalDateTime) - hence thread-safe.
 */
public final class BillSummary {

    private final int billId;
    private final String billType;
    private final String patientName;
    private final String doctorName;
    private final double subtotal;
    private final double tax;
    private final double total;
    private final LocalDateTime generatedAt;

    public BillSummary(int billId, String billType, String patientName, String doctorName,
                       double subtotal, double tax, double total) {
        this.billId = billId;
        this.billType = billType;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
        this.generatedAt = LocalDateTime.now();
    }

    public int getBillId() { return billId; }
    public String getBillType() { return billType; }
    public String getPatientName() { return patientName; }
    public String getDoctorName() { return doctorName; }
    public double getSubtotal() { return subtotal; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }

    @Override
    public String toString() {
        return String.format("Bill #%d [%s] %s -> Dr. %s | subtotal %.2f + tax %.2f = %.2f (%s)",
                billId, billType, patientName, doctorName, subtotal, tax, total, DateUtil.format(generatedAt));
    }
}
