package com.studysprint.app.model;

/**
 * Lifecycle status of a scheduled study task.
 */
public enum TaskStatus {
    COMPLETED("Completed"),
    IN_PROGRESS("In Progress"),
    OVERDUE("OverDue"),
    PAUSED("Paused"),
    PENDING("Scheduled");

    private final String displayLabel;

    TaskStatus(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }
}
