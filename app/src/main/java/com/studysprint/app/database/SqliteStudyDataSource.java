package com.studysprint.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.studysprint.app.exceptions.DatabaseOperationException;
import com.studysprint.app.interfaces.StudyDataSource;
import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.Exam;
import com.studysprint.app.model.MarkEntry;
import com.studysprint.app.model.StudentProfile;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.Subject;

import java.util.List;

/**
 * Full SQLite persistence implementation of StudyDataSource.
 * Coordinates StudyDatabaseHelper and concrete DAOs for durable local storage.
 */
public class SqliteStudyDataSource implements StudyDataSource {

    private static final String PREFS_NAME = "studysprint_db_prefs";
    private static final String KEY_SEEDED = "has_seeded_initial_data";
    private static final int PROFILE_ROW_ID = 1;

    private final StudyDatabaseHelper dbHelper;
    private final SharedPreferences prefs;

    private final SubjectDao subjectDao;
    private final TaskDao taskDao;
    private final AssignmentDao assignmentDao;
    private final ExamDao examDao;
    private final MarkDao markDao;

    public SqliteStudyDataSource(Context context) {
        Context appContext = context.getApplicationContext();
        this.dbHelper = new StudyDatabaseHelper(appContext);
        this.prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.subjectDao = new SubjectDao(dbHelper);
        this.taskDao = new TaskDao(dbHelper);
        this.assignmentDao = new AssignmentDao(dbHelper);
        this.examDao = new ExamDao(dbHelper);
        this.markDao = new MarkDao(dbHelper);

        ensureInitialSeed();
    }

    private synchronized void ensureInitialSeed() {
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            if (subjectDao.count() == 0 && taskDao.count() == 0 && assignmentDao.count() == 0) {
                seedFromSampleStore();
            }
            prefs.edit().putBoolean(KEY_SEEDED, true).apply();
        }
    }

    private void seedFromSampleStore() {
        InMemoryStudyStore seed = new InMemoryStudyStore();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            saveStudentProfile(seed.getStudentProfile());
            seed.getSubjects().forEach(subjectDao::insert);
            seed.getTasks().forEach(taskDao::insert);
            seed.getAssignments().forEach(assignmentDao::insert);
            seed.getExams().forEach(examDao::insert);
            seed.getMarks().forEach(markDao::insert);
            db.setTransactionSuccessful();
        } catch (Exception ex) {
            throw new DatabaseOperationException("Failed to seed initial StudySprint data", ex);
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public StudentProfile getStudentProfile() {
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                DatabaseContract.ProfileTable.TABLE_NAME,
                null,
                DatabaseContract.ProfileTable.COL_ID + " = ?",
                new String[]{String.valueOf(PROFILE_ROW_ID)},
                null, null, null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.ProfileTable.COL_NAME));
                String term = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseContract.ProfileTable.COL_TERM));
                int goal = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.ProfileTable.COL_GOAL_HOURS));
                boolean notif = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.ProfileTable.COL_NOTIFICATIONS)) == 1;
                boolean reminder = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseContract.ProfileTable.COL_DAILY_REMINDER)) == 1;
                return new StudentProfile(name, term, goal, notif, reminder);
            }
        } catch (Exception ex) {
            throw new DatabaseOperationException("Failed to read student profile", ex);
        }
        StudentProfile fallback = new StudentProfile("James", "Fall Semester 2026", 4, true, true);
        saveStudentProfile(fallback);
        return fallback;
    }

    @Override
    public void saveStudentProfile(StudentProfile profile) {
        if (profile == null) {
            throw new DatabaseOperationException("Cannot save null StudentProfile");
        }
        try {
            ContentValues cv = new ContentValues();
            cv.put(DatabaseContract.ProfileTable.COL_ID, PROFILE_ROW_ID);
            cv.put(DatabaseContract.ProfileTable.COL_NAME, profile.getStudentName());
            cv.put(DatabaseContract.ProfileTable.COL_TERM, profile.getAcademicTerm());
            cv.put(DatabaseContract.ProfileTable.COL_GOAL_HOURS, profile.getDailyGoalHours());
            cv.put(DatabaseContract.ProfileTable.COL_NOTIFICATIONS, profile.isNotificationsEnabled() ? 1 : 0);
            cv.put(DatabaseContract.ProfileTable.COL_DAILY_REMINDER, profile.isDailyReminderEnabled() ? 1 : 0);
            dbHelper.getWritableDatabase().insertWithOnConflict(
                    DatabaseContract.ProfileTable.TABLE_NAME,
                    null,
                    cv,
                    SQLiteDatabase.CONFLICT_REPLACE
            );
        } catch (Exception ex) {
            throw new DatabaseOperationException("Failed to save student profile", ex);
        }
    }

    @Override
    public List<Subject> getSubjects() {
        return subjectDao.findAll();
    }

    @Override
    public void insertSubject(Subject subject) {
        subjectDao.insert(subject);
    }

    @Override
    public void deleteSubject(String subjectId) {
        subjectDao.deleteById(subjectId);
    }

    @Override
    public List<StudyTask> getTasks() {
        return taskDao.findAll();
    }

    @Override
    public StudyTask getTaskById(String taskId) {
        return taskDao.findById(taskId);
    }

    @Override
    public void insertTask(StudyTask task) {
        taskDao.insert(task);
    }

    @Override
    public void updateTask(StudyTask task) {
        taskDao.update(task);
    }

    @Override
    public void deleteTask(String taskId) {
        taskDao.deleteById(taskId);
    }

    @Override
    public List<Assignment> getAssignments() {
        return assignmentDao.findAll();
    }

    @Override
    public void insertAssignment(Assignment assignment) {
        assignmentDao.insert(assignment);
    }

    @Override
    public void updateAssignment(Assignment assignment) {
        assignmentDao.update(assignment);
    }

    @Override
    public void deleteAssignment(String assignmentId) {
        assignmentDao.deleteById(assignmentId);
    }

    @Override
    public List<Exam> getExams() {
        return examDao.findAll();
    }

    @Override
    public void insertExam(Exam exam) {
        examDao.insert(exam);
    }

    @Override
    public void updateExam(Exam exam) {
        examDao.update(exam);
    }

    @Override
    public void deleteExam(String examId) {
        examDao.deleteById(examId);
    }

    @Override
    public List<MarkEntry> getMarks() {
        return markDao.findAll();
    }

    @Override
    public void insertMark(MarkEntry mark) {
        markDao.insert(mark);
    }

    @Override
    public void deleteMark(String markId) {
        markDao.deleteById(markId);
    }

    @Override
    public void resetToSeedData() {
        clearAllData();
        seedFromSampleStore();
        prefs.edit().putBoolean(KEY_SEEDED, true).apply();
    }

    @Override
    public void clearAllData() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            taskDao.deleteAll();
            assignmentDao.deleteAll();
            subjectDao.deleteAll();
            examDao.deleteAll();
            markDao.deleteAll();
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public void close() {
        dbHelper.close();
    }
}
