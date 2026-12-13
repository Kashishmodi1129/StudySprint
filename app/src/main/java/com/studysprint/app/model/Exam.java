package com.studysprint.app.model;

import java.util.UUID;

/**
 * Represents an upcoming or completed exam.
 */
public class Exam extends AcademicItem {
    private String dateDisplay;
    private String timeDisplay;
    private String room;
    private String syllabus;
    private int daysRemaining;
    private boolean completed;

    public Exam(String id, String title, String subject, String dateDisplay,
                String timeDisplay, String room, String syllabus,
                int daysRemaining, boolean completed) {
        super(id, title, subject);
        this.dateDisplay = dateDisplay;
        this.timeDisplay = timeDisplay;
        this.room = room;
        this.syllabus = syllabus;
        this.daysRemaining = daysRemaining;
        this.completed = completed;
    }

    /**
     * Overloaded convenience constructor for creating a new upcoming exam.
     */
    public Exam(String title, String subject, String timeDisplay, String room, int daysRemaining) {
        this("ex_" + UUID.randomUUID().toString().substring(0, 8),
                title, subject, "In " + daysRemaining + " days",
                timeDisplay, room, "Core Units", daysRemaining, false);
    }

    @Override
    public String getCategoryLabel() {
        return "Exam";
    }

    @Override
    public String getSummaryLine() {
        return getTitle() + " (" + getSubject() + ") • " + dateDisplay + " at " + timeDisplay + " • " + room;
    }

    @Override
    public boolean isActionable() {
        return !completed;
    }

    public String getDateDisplay() { return dateDisplay; }
    public void setDateDisplay(String dateDisplay) { this.dateDisplay = dateDisplay; }

    public String getTimeDisplay() { return timeDisplay; }
    public void setTimeDisplay(String timeDisplay) { this.timeDisplay = timeDisplay; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public String getSyllabus() { return syllabus; }
    public void setSyllabus(String syllabus) { this.syllabus = syllabus; }

    public int getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(int daysRemaining) { this.daysRemaining = daysRemaining; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
