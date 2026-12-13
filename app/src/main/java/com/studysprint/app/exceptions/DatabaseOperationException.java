package com.studysprint.app.exceptions;

/**
 * Thrown when a SQLite database read, write, or transaction fails.
 */
public class DatabaseOperationException extends StudySprintException {
    public DatabaseOperationException(String message) {
        super(message);
    }

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
