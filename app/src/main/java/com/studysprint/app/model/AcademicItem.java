package com.studysprint.app.model;

import com.studysprint.app.interfaces.Identifiable;

/**
 * Abstract base class representing any schedulable or trackable academic item.
 * Demonstrates inheritance, encapsulation, and runtime polymorphism across
 * StudyTask, Assignment, and Exam models.
 */
public abstract class AcademicItem implements Identifiable {
    private String id;
    private String title;
    private String subject;

    protected AcademicItem(String id, String title, String subject) {
        this.id = id;
        this.title = title;
        this.subject = subject;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public abstract String getCategoryLabel();

    public abstract String getSummaryLine();

    public abstract boolean isActionable();
}
