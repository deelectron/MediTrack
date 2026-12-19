package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.util.Scanner;

/** Reads validated input from the console, re-asking until the value is acceptable. */
public class ConsoleInput {

    /** Converts text into a value or throws {@link InvalidDataException}. */
    @FunctionalInterface
    public interface Parser<T> {
        T parse(String text) throws InvalidDataException;
    }

    private final Scanner scanner = new Scanner(System.in);

    /** Raw line. Throws NoSuchElementException when the input stream is closed. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    /**
     * Asks until the parser accepts the answer.
     * @param current when not null, pressing Enter keeps it (used by update screens)
     */
    public <T> T read(String prompt, String current, Parser<T> parser) {
        while (true) {
            String line = readLine(prompt + (current != null ? " [" + current + "]" : "") + ": ").trim();
            if (line.isEmpty() && current != null) {
                line = current;
            }
            try {
                return parser.parse(line);
            } catch (InvalidDataException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    public <T> T read(String prompt, Parser<T> parser) {
        return read(prompt, null, parser);
    }

    public int readInt(String prompt, int min, int max) {
        return read(prompt, s -> {
            int v = toInt(s);
            if (v < min || v > max) {
                throw new InvalidDataException("Enter a number between " + min + " and " + max);
            }
            return v;
        });
    }

    public double readDouble(String prompt, double min, double max) {
        return read(prompt, s -> {
            double v;
            try {
                v = Double.parseDouble(s.trim());
            } catch (NumberFormatException e) {
                throw new InvalidDataException("Not a number: " + s, e);
            }
            if (v < min || v > max) {
                throw new InvalidDataException("Enter a value between " + min + " and " + max);
            }
            return v;
        });
    }

    public LocalDateTime readDateTime(String prompt) {
        return read(prompt + " (yyyy-MM-dd HH:mm)", DateUtil::parseDateTime);
    }

    /** Shows a numbered list of enum constants and returns the chosen one. */
    public <E extends Enum<E>> E readEnum(String prompt, E[] values) {
        for (int i = 0; i < values.length; i++) {
            System.out.println("  " + (i + 1) + ". " + values[i]);
        }
        return values[readInt(prompt, 1, values.length) - 1];
    }

    public boolean confirm(String question) {
        return read(question + " (y/n)", s -> {
            String t = s.trim().toLowerCase();
            if (t.equals("y") || t.equals("yes")) return true;
            if (t.equals("n") || t.equals("no")) return false;
            throw new InvalidDataException("Please answer y or n");
        });
    }

    public static int toInt(String text) throws InvalidDataException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Not a whole number: " + text, e);
        }
    }
}
