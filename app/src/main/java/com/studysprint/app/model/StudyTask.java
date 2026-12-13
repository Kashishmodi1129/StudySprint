package com.studysprint.app.model;

import java.util.UUID;

/**
 * Represents a study session or task on the planner timeline.
 */
public class StudyTask extends AcademicItem {
    private String chapterTopic;
    private String professor;
    private String startTime;
    private String endTime;
    private String dateIso;
    private String taskType;
    private TaskStatus status;
    private PriorityLevel priority;
    private String notes;
    private int cardThemeIndex;

    /**
     * Full constructor used when hydrating records from SQLite or seed data.
     */
    public StudyTask(String id, String title, String subject, String chapterTopic,
                     String professor, String startTime, String endTime, String dateIso,
                     String taskType, TaskStatus status, PriorityLevel priority,
                     String notes, int cardThemeIndex) {
        super(id, title, subject);
        this.chapterTopic = chapterTopic;
        this.professor = professor;
        this.startTime = startTime;
        this.endTime = endTime;
        this.dateIso = dateIso;
        this.taskType = taskType;
        this.status = status;
        this.priority = priority;
        this.notes = notes;
        this.cardThemeIndex = cardThemeIndex;
    }

    /**
     * Overloaded convenience constructor for creating a new scheduled task with defaults.
     */
    public StudyTask(String title, String subject, String chapterTopic,
                     String startTime, String endTime, String dateIso, String taskType) {
        this("task_" + UUID.randomUUID().toString().substring(0, 8),
                title, subject, chapterTopic, "", startTime, endTime, dateIso,
                taskType, TaskStatus.PENDING, PriorityLevel.MEDIUM, "", 0);
    }

    @Override
    public String getCategoryLabel() {
        return "Study Task";
    }

    @Override
    public String getSummaryLine() {
        return startTime + "–" + endTime + " • " + getSubject() + " (" + chapterTopic + ") ["
                + status.getDisplayLabel() + "]";
    }

    @Override
    public boolean isActionable() {
        return status != TaskStatus.COMPLETED;
    }

    public String getChapterTopic() { return chapterTopic; }
    public void setChapterTopic(String chapterTopic) { this.chapterTopic = chapterTopic; }

    public String getProfessor() { return professor; }
    public void setProfessor(String professor) { this.professor = professor; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getDateIso() { return dateIso; }
    public void setDateIso(String dateIso) { this.dateIso = dateIso; }

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public PriorityLevel getPriority() { return priority; }
    public void setPriority(PriorityLevel priority) { this.priority = priority; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public int getCardThemeIndex() { return cardThemeIndex; }
    public void setCardThemeIndex(int cardThemeIndex) { this.cardThemeIndex = cardThemeIndex; }
}
