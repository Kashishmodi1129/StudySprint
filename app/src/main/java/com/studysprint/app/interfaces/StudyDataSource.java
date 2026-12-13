package com.studysprint.app.interfaces;

import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.MarkEntry;
import com.studysprint.app.model.StudentProfile;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.Subject;

import java.util.List;

/**
 * Persistence abstraction implemented by SQLite in production and in-memory store for isolated tests.
 */
public interface StudyDataSource {
    StudentProfile getStudentProfile();
    void saveStudentProfile(StudentProfile profile);

    List<Subject> getSubjects();
    void insertSubject(Subject subject);
    void deleteSubject(String subjectId);

    List<StudyTask> getTasks();
    StudyTask getTaskById(String taskId);
    void insertTask(StudyTask task);
    void updateTask(StudyTask task);
    void deleteTask(String taskId);

    List<Assignment> getAssignments();
    void insertAssignment(Assignment assignment);
    void updateAssignment(Assignment assignment);
    void deleteAssignment(String assignmentId);

    List<Exam> getExams();
    void insertExam(Exam exam);
    void updateExam(Exam exam);
    void deleteExam(String examId);

    List<MarkEntry> getMarks();
    void insertMark(MarkEntry mark);
    void deleteMark(String markId);

    void resetToSeedData();
    void clearAllData();
}
