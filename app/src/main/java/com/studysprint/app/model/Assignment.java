package com.studysprint.app.model;

import com.studysprint.app.utils.DateUtils;

import java.util.UUID;

/**
 * Represents a student assignment displayed on the Home Dashboard and Assignment Tracker.
 */
public class Assignment extends AcademicItem {
    private PriorityLevel priority;
    private String dueDateDisplay;
    private String dueTimeDisplay;
    private String dateIso;
    private boolean completed;
    private String description;

    public Assignment(String id, String title, String subject, PriorityLevel priority,
                      String dueDateDisplay, String dueTimeDisplay, String dateIso,
                      boolean completed, String description) {
        super(id, title, subject);
        this.priority = priority;
        this.dueDateDisplay = dueDateDisplay;
        this.dueTimeDisplay = dueTimeDisplay;
        this.dateIso = dateIso;
        this.completed = completed;
        this.description = description;
    }

    /**
     * Overloaded convenience constructor for creating a new pending assignment for today.
     */
    public Assignment(String title, String subject, PriorityLevel priority, String dueTimeDisplay) {
        this("asg_" + UUID.randomUUID().toString().substring(0, 8),
                title, subject, priority, DateUtils.getTodayFormattedFull(),
                dueTimeDisplay, DateUtils.getTodayIso(), false, "");
    }

    @Override
    public String getCategoryLabel() {
        return "Assignment";
    }

    @Override
    public String getSummaryLine() {
        return getTitle() + " (" + getSubject() + ") — due " + dueDateDisplay + " at " + dueTimeDisplay;
    }

    @Override
    public boolean isActionable() {
        return !completed;
    }

    public PriorityLevel getPriority() { return priority; }
    public void setPriority(PriorityLevel priority) { this.priority = priority; }

    public String getDueDateDisplay() { return dueDateDisplay; }
    public void setDueDateDisplay(String dueDateDisplay) { this.dueDateDisplay = dueDateDisplay; }

    public String getDueTimeDisplay() { return dueTimeDisplay; }
    public void setDueTimeDisplay(String dueTimeDisplay) { this.dueTimeDisplay = dueTimeDisplay; }

    public String getDateIso() { return dateIso; }
    public void setDateIso(String dateIso) { this.dateIso = dateIso; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
