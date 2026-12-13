package com.studysprint.app.exceptions;

/**
 * Thrown when a requested task, assignment, subject, or exam cannot be located.
 */
public class EntityNotFoundException extends StudySprintException {
    public EntityNotFoundException(String entityType, String id) {
        super(entityType + " not found for id: " + id);
    }
}
