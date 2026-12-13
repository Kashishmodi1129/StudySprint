package com.studysprint.app.model;

/**
 * Priority level for tasks and assignments.
 */
public enum PriorityLevel {
    HIGH("High Priority"),
    MEDIUM("Medium Priority"),
    LOW("Low Priority");

    private final String label;

    PriorityLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
