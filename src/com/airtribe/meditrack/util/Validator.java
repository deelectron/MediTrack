package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/** Centralized validation. Every setter/constructor in the entities delegates here. */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");

    private Validator() {
    }

    public static String requireNonBlank(String value, String fieldName) throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName + " must not be empty");
        }
        return value.trim();
    }

    public static <T> T requireNonNull(T value, String fieldName) throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException(fieldName + " must not be null");
        }
        return value;
    }

    public static int validateAge(int age) throws InvalidDataException {
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new InvalidDataException(
                    "Age must be between " + Constants.MIN_AGE + " and " + Constants.MAX_AGE + " but was " + age);
        }
        return age;
    }

    public static String validateEmail(String email) throws InvalidDataException {
        requireNonBlank(email, "Email");
        if (!EMAIL.matcher(email.trim()).matches()) {
            throw new InvalidDataException("Invalid email: " + email);
        }
        return email.trim();
    }

    public static String validatePhone(String phone) throws InvalidDataException {
        requireNonBlank(phone, "Phone");
        if (!PHONE.matcher(phone.trim()).matches()) {
            throw new InvalidDataException("Phone must be exactly 10 digits: " + phone);
        }
        return phone.trim();
    }

    public static double validateNonNegative(double amount, String fieldName) throws InvalidDataException {
        if (Double.isNaN(amount) || amount < 0) {
            throw new InvalidDataException(fieldName + " must be >= 0 but was " + amount);
        }
        return amount;
    }

    public static LocalDateTime validateFuture(LocalDateTime dateTime) throws InvalidDataException {
        requireNonNull(dateTime, "Appointment time");
        if (!dateTime.isAfter(LocalDateTime.now())) {
            throw new InvalidDataException("Appointment time must be in the future: " + dateTime);
        }
        return dateTime;
    }
}
