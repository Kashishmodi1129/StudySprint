package com.studysprint.app.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.studysprint.app.model.MarkEntry;

/**
 * SQLite DAO for MarkEntry assessment score records.
 */
public class MarkDao extends BaseSqliteDao<MarkEntry> {

    public MarkDao(StudyDatabaseHelper dbHelper) {
        super(dbHelper);
    }

    @Override
    protected String getTableName() {
        return DatabaseContract.MarkTable.TABLE_NAME;
    }

    @Override
    protected String getIdColumn() {
        return DatabaseContract.MarkTable.COL_ID;
    }

    @Override
    protected ContentValues toContentValues(MarkEntry item) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseContract.MarkTable.COL_ID, item.getId());
        cv.put(DatabaseContract.MarkTable.COL_SUBJECT, item.getSubject());
        cv.put(DatabaseContract.MarkTable.COL_ASSESSMENT, item.getAssessmentTitle());
        cv.put(DatabaseContract.MarkTable.COL_SCORE, item.getScoreObtained());
        cv.put(DatabaseContract.MarkTable.COL_MAX_SCORE, item.getMaxScore());
        cv.put(DatabaseContract.MarkTable.COL_DATE, item.getDateDisplay());
        return cv;
    }

    @Override
    protected MarkEntry fromCursor(Cursor c) {
        String id = c.getString(c.getColumnIndexOrThrow(DatabaseContract.MarkTable.COL_ID));
        String subject = c.getString(c.getColumnIndexOrThrow(DatabaseContract.MarkTable.COL_SUBJECT));
        String assessment = c.getString(c.getColumnIndexOrThrow(DatabaseContract.MarkTable.COL_ASSESSMENT));
        double score = c.getDouble(c.getColumnIndexOrThrow(DatabaseContract.MarkTable.COL_SCORE));
        double max = c.getDouble(c.getColumnIndexOrThrow(DatabaseContract.MarkTable.COL_MAX_SCORE));
        String date = c.getString(c.getColumnIndexOrThrow(DatabaseContract.MarkTable.COL_DATE));
        return new MarkEntry(id, subject, assessment, score, max, date);
    }
}
