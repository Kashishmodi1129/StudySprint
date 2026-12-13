package com.studysprint.app.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.studysprint.app.model.Exam;

/**
 * SQLite DAO for Exam records.
 */
public class ExamDao extends BaseSqliteDao<Exam> {

    public ExamDao(StudyDatabaseHelper dbHelper) {
        super(dbHelper);
    }

    @Override
    protected String getTableName() {
        return DatabaseContract.ExamTable.TABLE_NAME;
    }

    @Override
    protected String getIdColumn() {
        return DatabaseContract.ExamTable.COL_ID;
    }

    @Override
    protected String getDefaultOrderBy() {
        return DatabaseContract.ExamTable.COL_COMPLETED + " ASC, "
                + DatabaseContract.ExamTable.COL_DAYS_REMAINING + " ASC";
    }

    @Override
    protected ContentValues toContentValues(Exam item) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseContract.ExamTable.COL_ID, item.getId());
        cv.put(DatabaseContract.ExamTable.COL_TITLE, item.getTitle());
        cv.put(DatabaseContract.ExamTable.COL_SUBJECT, item.getSubject());
        cv.put(DatabaseContract.ExamTable.COL_DATE, item.getDateDisplay());
        cv.put(DatabaseContract.ExamTable.COL_TIME, item.getTimeDisplay());
        cv.put(DatabaseContract.ExamTable.COL_ROOM, item.getRoom());
        cv.put(DatabaseContract.ExamTable.COL_SYLLABUS, item.getSyllabus());
        cv.put(DatabaseContract.ExamTable.COL_DAYS_REMAINING, item.getDaysRemaining());
        cv.put(DatabaseContract.ExamTable.COL_COMPLETED, item.isCompleted() ? 1 : 0);
        return cv;
    }

    @Override
    protected Exam fromCursor(Cursor c) {
        String id = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_ID));
        String title = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_TITLE));
        String subject = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_SUBJECT));
        String dateDisplay = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_DATE));
        String timeDisplay = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_TIME));
        String room = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_ROOM));
        String syllabus = c.getString(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_SYLLABUS));
        int days = c.getInt(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_DAYS_REMAINING));
        boolean completed = c.getInt(c.getColumnIndexOrThrow(DatabaseContract.ExamTable.COL_COMPLETED)) == 1;
        return new Exam(id, title, subject, dateDisplay, timeDisplay, room, syllabus, days, completed);
    }
}
