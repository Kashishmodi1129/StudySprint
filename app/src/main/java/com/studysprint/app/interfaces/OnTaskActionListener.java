package com.studysprint.app.interfaces;

import com.studysprint.app.model.StudyTask;

public interface OnTaskActionListener {
    void onTaskClick(StudyTask task);
    void onTaskToggleComplete(StudyTask task);
    void onTaskOptionsClick(StudyTask task);
}
