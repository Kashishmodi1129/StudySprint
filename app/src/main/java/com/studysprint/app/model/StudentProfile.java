package com.studysprint.app.model;

/**
 * Stores editable student profile and app preferences.
 */
public class StudentProfile {
    private String studentName;
    private String academicTerm;
    private int dailyGoalHours;
    private boolean notificationsEnabled;
    private boolean dailyReminderEnabled;

    public StudentProfile(String studentName, String academicTerm, int dailyGoalHours,
                          boolean notificationsEnabled, boolean dailyReminderEnabled) {
        this.studentName = studentName;
        this.academicTerm = academicTerm;
        this.dailyGoalHours = dailyGoalHours;
        this.notificationsEnabled = notificationsEnabled;
        this.dailyReminderEnabled = dailyReminderEnabled;
    }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getAcademicTerm() { return academicTerm; }
    public void setAcademicTerm(String academicTerm) { this.academicTerm = academicTerm; }

    public int getDailyGoalHours() { return dailyGoalHours; }
    public void setDailyGoalHours(int dailyGoalHours) { this.dailyGoalHours = dailyGoalHours; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public boolean isDailyReminderEnabled() { return dailyReminderEnabled; }
    public void setDailyReminderEnabled(boolean dailyReminderEnabled) {
        this.dailyReminderEnabled = dailyReminderEnabled;
    }
}
