package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Date/time parsing and formatting helpers using one app-wide format. */
public final class DateUtil {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private DateUtil() {
    }

    public static LocalDate parseDate(String text) throws InvalidDataException {
        try {
            return LocalDate.parse(text.trim(), DATE_FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new InvalidDataException("Date must be in yyyy-MM-dd format: " + text, e);
        }
    }

    public static LocalDateTime parseDateTime(String text) throws InvalidDataException {
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME_FORMAT);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new InvalidDataException("Date-time must be in 'yyyy-MM-dd HH:mm' format: " + text, e);
        }
    }

    public static String format(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME_FORMAT);
    }
}
