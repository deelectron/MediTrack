package com.airtribe.meditrack.exception;

/** Thrown when user or file data fails validation (checked exception). */
public class InvalidDataException extends Exception {

    public InvalidDataException(String message) {
        super(message);
    }

    /** Exception chaining: keeps the original cause. */
    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
