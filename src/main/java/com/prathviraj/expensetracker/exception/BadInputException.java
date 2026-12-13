package com.prathviraj.expensetracker.exception;

/** The caller sent something we cannot use (maps to HTTP 400). */
public class BadInputException extends RuntimeException {
    public BadInputException(String message) {
        super(message);
    }
}
