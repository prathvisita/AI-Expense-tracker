package com.prathviraj.expensetracker.exception;

/** The AI provider failed or returned output that did not pass validation (maps to HTTP 502). */
public class AiOutputException extends RuntimeException {
    public AiOutputException(String message) {
        super(message);
    }

    public AiOutputException(String message, Throwable cause) {
        super(message, cause);
    }
}
