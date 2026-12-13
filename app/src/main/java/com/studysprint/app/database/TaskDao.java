package com.studysprint.app.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.studysprint.app.model.PriorityLevel;
import com.studysprint.app.model.StudyTask;
import com.studysprint.app.model.TaskStatus;

/**
 * SQLite DAO for StudyTask timeline records.
 */
public class TaskDao extends BaseSqliteDao<StudyTask> {

    public TaskDao(StudyDatabaseHelper dbHelper) {
        super(dbHelper);
    }

    @Override
    protected String getTableName() {
        return DatabaseContract.TaskTable.TABLE_NAME;
    }

    @Override
    protected String getIdColumn() {
        return DatabaseContract.TaskTable.COL_ID;
    }

    @Override
    protected String getDefaultOrderBy() {
        return DatabaseContract.TaskTable.COL_DATE_ISO + " ASC, "
                + DatabaseContract.TaskTable.COL_START_TIME + " ASC";
    }

    @Override
    protected ContentValues toContentValues(StudyTask task) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseContract.TaskTable.COL_ID, task.getId());
        cv.put(DatabaseContract.TaskTable.COL_TITLE, task.getTitle());
        cv.put(DatabaseContract.TaskTable.COL_SUBJECT, task.getSubject());
        cv.put(DatabaseContract.TaskTable.COL_CHAPTER, task.getChapterTopic());
        cv.put(DatabaseContract.TaskTable.COL_PROFESSOR, task.getProfessor());
        cv.put(DatabaseContract.TaskTable.COL_START_TIME, task.getStartTime());
        cv.put(DatabaseContract.TaskTable.COL_END_TIME, task.getEndTime());
        cv.put(DatabaseContract.TaskTable.COL_DATE_ISO, task.getDateIso());
        cv.put(DatabaseContract.TaskTable.COL_TASK_TYPE, task.getTaskType());
        cv.put(DatabaseContract.TaskTable.COL_STATUS, task.getStatus().name());
        cv.put(DatabaseContract.TaskTable.COL_PRIORITY, task.getPriority().name());
        cv.put(DatabaseContract.TaskTable.COL_NOTES, task.getNotes());
        cv.put(DatabaseContract.TaskTable.COL_THEME_INDEX, task.getCardThemeIndex());
        return cv;
    }

    @Override
    protected StudyTask fromCursor(Cursor c) {
        String id = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_ID));
        String title = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_TITLE));
        String subject = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_SUBJECT));
        String chapter = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_CHAPTER));
        String professor = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_PROFESSOR));
        String startTime = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_START_TIME));
        String endTime = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_END_TIME));
        String dateIso = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_DATE_ISO));
        String taskType = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_TASK_TYPE));
        String statusStr = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_STATUS));
        String priorityStr = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_PRIORITY));
        String notes = c.getString(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_NOTES));
        int themeIndex = c.getInt(c.getColumnIndexOrThrow(DatabaseContract.TaskTable.COL_THEME_INDEX));

        TaskStatus status;
        try {
            status = TaskStatus.valueOf(statusStr);
        } catch (Exception ex) {
            status = TaskStatus.PENDING;
        }

        PriorityLevel priority;
        try {
            priority = PriorityLevel.valueOf(priorityStr);
        } catch (Exception ex) {
            priority = PriorityLevel.MEDIUM;
        }

        return new StudyTask(id, title, subject, chapter, professor,
                startTime, endTime, dateIso, taskType, status, priority, notes, themeIndex);
    }
}
