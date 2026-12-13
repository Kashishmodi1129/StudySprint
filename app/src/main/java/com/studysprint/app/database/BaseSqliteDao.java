package com.studysprint.app.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.studysprint.app.exceptions.DatabaseOperationException;
import com.studysprint.app.interfaces.Identifiable;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic SQLite Data Access Object providing reusable CRUD operations.
 * Demonstrates Generics, Inheritance, Abstract Methods, and Custom Exceptions.
 *
 * @param <T> domain entity implementing Identifiable
 */
public abstract class BaseSqliteDao<T extends Identifiable> {

    protected final StudyDatabaseHelper dbHelper;

    protected BaseSqliteDao(StudyDatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    protected abstract String getTableName();

    protected abstract String getIdColumn();

    protected abstract ContentValues toContentValues(T item);

    protected abstract T fromCursor(Cursor cursor);

    protected String getDefaultOrderBy() {
        return null;
    }

    public void insert(T item) {
        if (item == null || item.getId() == null) {
            throw new DatabaseOperationException("Cannot insert null entity or null id into " + getTableName());
        }
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            long rowId = db.insertWithOnConflict(
                    getTableName(),
                    null,
                    toContentValues(item),
                    SQLiteDatabase.CONFLICT_REPLACE
            );
            if (rowId == -1) {
                throw new DatabaseOperationException("Insert failed for " + getTableName() + " id=" + item.getId());
            }
        } catch (DatabaseOperationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite insert error on " + getTableName(), ex);
        }
    }

    public void update(T item) {
        if (item == null || item.getId() == null) {
            throw new DatabaseOperationException("Cannot update null entity in " + getTableName());
        }
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int rows = db.update(
                    getTableName(),
                    toContentValues(item),
                    getIdColumn() + " = ?",
                    new String[]{item.getId()}
            );
            if (rows == 0) {
                insert(item);
            }
        } catch (DatabaseOperationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite update error on " + getTableName(), ex);
        }
    }

    public int deleteById(String id) {
        if (id == null) return 0;
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            return db.delete(getTableName(), getIdColumn() + " = ?", new String[]{id});
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite delete error on " + getTableName(), ex);
        }
    }

    public void deleteAll() {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete(getTableName(), null, null);
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite clear error on " + getTableName(), ex);
        }
    }

    public T findById(String id) {
        if (id == null) return null;
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                getTableName(),
                null,
                getIdColumn() + " = ?",
                new String[]{id},
                null,
                null,
                null
        )) {
            if (cursor != null && cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
            return null;
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite findById error on " + getTableName(), ex);
        }
    }

    public List<T> findAll() {
        List<T> items = new ArrayList<>();
        try (Cursor cursor = dbHelper.getReadableDatabase().query(
                getTableName(),
                null,
                null,
                null,
                null,
                null,
                getDefaultOrderBy()
        )) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    items.add(fromCursor(cursor));
                }
            }
            return items;
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite findAll error on " + getTableName(), ex);
        }
    }

    public int count() {
        try (Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + getTableName(), null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } catch (Exception ex) {
            throw new DatabaseOperationException("SQLite count error on " + getTableName(), ex);
        }
    }
}
