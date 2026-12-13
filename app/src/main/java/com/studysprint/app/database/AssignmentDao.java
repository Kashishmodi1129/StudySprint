package com.studysprint.app.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.studysprint.app.model.Assignment;
import com.studysprint.app.model.PriorityLevel;

/**
 * SQLite DAO for Assignment records.
 */
public class AssignmentDao extends BaseSqliteDao<Assignment> {

    public AssignmentDao(StudyDatabaseHelper dbHelper) {
        super(dbHelper);
    }

    @Override
    protected String getTableName() {
        return DatabaseContract.AssignmentTable.TABLE_NAME;
    }

    @Override
    protected String getIdColumn() {
        return DatabaseContract.AssignmentTable.COL_ID;
    }

    @Override
    protected String getDefaultOrderBy() {
        return DatabaseContract.AssignmentTable.COL_COMPLETED + " ASC, "
                + DatabaseContract.AssignmentTable.COL_DATE_ISO + " ASC";
    }

    @Override
    protected ContentValues toContentValues(Assignment item) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseContract.AssignmentTable.COL_ID, item.getId());
        cv.put(DatabaseContract.AssignmentTable.COL_TITLE, item.getTitle());
        cv.put(DatabaseContract.AssignmentTable.COL_SUBJECT, item.getSubject());
        cv.put(DatabaseContract.AssignmentTable.COL_PRIORITY, item.getPriority().name());
        cv.put(DatabaseContract.AssignmentTable.COL_DUE_DATE, item.getDueDateDisplay());
        cv.put(DatabaseContract.AssignmentTable.COL_DUE_TIME, item.getDueTimeDisplay());
        cv.put(DatabaseContract.AssignmentTable.COL_DATE_ISO, item.getDateIso());
        cv.put(DatabaseContract.AssignmentTable.COL_COMPLETED, item.isCompleted() ? 1 : 0);
        cv.put(DatabaseContract.AssignmentTable.COL_DESCRIPTION, item.getDescription());
        return cv;
    }

    @Override
    protected Assignment fromCursor(Cursor c) {
        String id = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_ID));
        String title = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_TITLE));
        String subject = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_SUBJECT));
        String priorityStr = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_PRIORITY));
        String dueDate = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_DUE_DATE));
        String dueTime = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_DUE_TIME));
        String dateIso = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_DATE_ISO));
        boolean completed = c.getInt(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_COMPLETED)) == 1;
        String desc = c.getString(c.getColumnIndexOrThrow(DatabaseContract.AssignmentTable.COL_DESCRIPTION));

        PriorityLevel priority;
        try {
            priority = PriorityLevel.valueOf(priorityStr);
        } catch (Exception ex) {
            priority = PriorityLevel.MEDIUM;
        }

        return new Assignment(id, title, subject, priority, dueDate, dueTime, dateIso, completed, desc);
    }
}
