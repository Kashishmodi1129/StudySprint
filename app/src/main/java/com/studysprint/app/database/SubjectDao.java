package com.studysprint.app.database;

import android.content.ContentValues;
import android.database.Cursor;

import com.studysprint.app.model.Subject;

/**
 * SQLite DAO for Subject records.
 */
public class SubjectDao extends BaseSqliteDao<Subject> {

    public SubjectDao(StudyDatabaseHelper dbHelper) {
        super(dbHelper);
    }

    @Override
    protected String getTableName() {
        return DatabaseContract.SubjectTable.TABLE_NAME;
    }

    @Override
    protected String getIdColumn() {
        return DatabaseContract.SubjectTable.COL_ID;
    }

    @Override
    protected String getDefaultOrderBy() {
        return DatabaseContract.SubjectTable.COL_NAME + " ASC";
    }

    @Override
    protected ContentValues toContentValues(Subject item) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseContract.SubjectTable.COL_ID, item.getId());
        cv.put(DatabaseContract.SubjectTable.COL_NAME, item.getName());
        cv.put(DatabaseContract.SubjectTable.COL_CODE, item.getCode());
        cv.put(DatabaseContract.SubjectTable.COL_PROFESSOR, item.getProfessor());
        cv.put(DatabaseContract.SubjectTable.COL_CREDITS, item.getCredits());
        cv.put(DatabaseContract.SubjectTable.COL_THEME_INDEX, item.getCardThemeIndex());
        return cv;
    }

    @Override
    protected Subject fromCursor(Cursor c) {
        String id = c.getString(c.getColumnIndexOrThrow(DatabaseContract.SubjectTable.COL_ID));
        String name = c.getString(c.getColumnIndexOrThrow(DatabaseContract.SubjectTable.COL_NAME));
        String code = c.getString(c.getColumnIndexOrThrow(DatabaseContract.SubjectTable.COL_CODE));
        String professor = c.getString(c.getColumnIndexOrThrow(DatabaseContract.SubjectTable.COL_PROFESSOR));
        int credits = c.getInt(c.getColumnIndexOrThrow(DatabaseContract.SubjectTable.COL_CREDITS));
        int themeIndex = c.getInt(c.getColumnIndexOrThrow(DatabaseContract.SubjectTable.COL_THEME_INDEX));
        return new Subject(id, name, code, professor, credits, themeIndex);
    }
}
