package com.studysprint.app.exceptions;

/**
 * Thrown when user-submitted form input fails validation rules.
 */
public class ValidationException extends StudySprintException {
    private final String fieldName;

    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
