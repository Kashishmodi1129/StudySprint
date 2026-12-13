package com.studysprint.app.exceptions;

/**
 * Base checked/unchecked exception for StudySprint domain errors.
 */
public class StudySprintException extends RuntimeException {
    public StudySprintException(String message) {
        super(message);
    }

    public StudySprintException(String message, Throwable cause) {
        super(message, cause);
    }
}
