package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.constants.Constants;

/** Something that can be paid for. Tax logic is provided as default methods. */
public interface Payable {

    /** Amount before tax. */
    double getAmount();

    /** Default tax rate; implementors may override. */
    default double getTaxRate() {
        return Constants.TAX_RATE;
    }

    default double getTaxAmount() {
        return round2(getAmount() * getTaxRate());
    }

    default double getTotalPayable() {
        return round2(getAmount() + getTaxAmount());
    }

    /** Rounds to 2 decimals: Math.round gives a long, which is implicitly WIDENED back to double by the division. */
    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
