package com.studysprint.app.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Manages SQLite schema creation and upgrades for all StudySprint entities.
 */
public class StudyDatabaseHelper extends SQLiteOpenHelper {

    public StudyDatabaseHelper(Context context) {
        super(context, DatabaseContract.DATABASE_NAME, null, DatabaseContract.DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + DatabaseContract.ProfileTable.TABLE_NAME + " ("
                + DatabaseContract.ProfileTable.COL_ID + " INTEGER PRIMARY KEY, "
                + DatabaseContract.ProfileTable.COL_NAME + " TEXT NOT NULL, "
                + DatabaseContract.ProfileTable.COL_TERM + " TEXT NOT NULL, "
                + DatabaseContract.ProfileTable.COL_GOAL_HOURS + " INTEGER DEFAULT 4, "
                + DatabaseContract.ProfileTable.COL_NOTIFICATIONS + " INTEGER DEFAULT 1, "
                + DatabaseContract.ProfileTable.COL_DAILY_REMINDER + " INTEGER DEFAULT 1)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + DatabaseContract.SubjectTable.TABLE_NAME + " ("
                + DatabaseContract.SubjectTable.COL_ID + " TEXT PRIMARY KEY, "
                + DatabaseContract.SubjectTable.COL_NAME + " TEXT NOT NULL, "
                + DatabaseContract.SubjectTable.COL_CODE + " TEXT, "
                + DatabaseContract.SubjectTable.COL_PROFESSOR + " TEXT, "
                + DatabaseContract.SubjectTable.COL_CREDITS + " INTEGER DEFAULT 3, "
                + DatabaseContract.SubjectTable.COL_THEME_INDEX + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + DatabaseContract.TaskTable.TABLE_NAME + " ("
                + DatabaseContract.TaskTable.COL_ID + " TEXT PRIMARY KEY, "
                + DatabaseContract.TaskTable.COL_TITLE + " TEXT NOT NULL, "
                + DatabaseContract.TaskTable.COL_SUBJECT + " TEXT NOT NULL, "
                + DatabaseContract.TaskTable.COL_CHAPTER + " TEXT, "
                + DatabaseContract.TaskTable.COL_PROFESSOR + " TEXT, "
                + DatabaseContract.TaskTable.COL_START_TIME + " TEXT, "
                + DatabaseContract.TaskTable.COL_END_TIME + " TEXT, "
                + DatabaseContract.TaskTable.COL_DATE_ISO + " TEXT NOT NULL, "
                + DatabaseContract.TaskTable.COL_TASK_TYPE + " TEXT, "
                + DatabaseContract.TaskTable.COL_STATUS + " TEXT NOT NULL, "
                + DatabaseContract.TaskTable.COL_PRIORITY + " TEXT NOT NULL, "
                + DatabaseContract.TaskTable.COL_NOTES + " TEXT, "
                + DatabaseContract.TaskTable.COL_THEME_INDEX + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + DatabaseContract.AssignmentTable.TABLE_NAME + " ("
                + DatabaseContract.AssignmentTable.COL_ID + " TEXT PRIMARY KEY, "
                + DatabaseContract.AssignmentTable.COL_TITLE + " TEXT NOT NULL, "
                + DatabaseContract.AssignmentTable.COL_SUBJECT + " TEXT NOT NULL, "
                + DatabaseContract.AssignmentTable.COL_PRIORITY + " TEXT NOT NULL, "
                + DatabaseContract.AssignmentTable.COL_DUE_DATE + " TEXT, "
                + DatabaseContract.AssignmentTable.COL_DUE_TIME + " TEXT, "
                + DatabaseContract.AssignmentTable.COL_DATE_ISO + " TEXT, "
                + DatabaseContract.AssignmentTable.COL_COMPLETED + " INTEGER DEFAULT 0, "
                + DatabaseContract.AssignmentTable.COL_DESCRIPTION + " TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + DatabaseContract.ExamTable.TABLE_NAME + " ("
                + DatabaseContract.ExamTable.COL_ID + " TEXT PRIMARY KEY, "
                + DatabaseContract.ExamTable.COL_TITLE + " TEXT NOT NULL, "
                + DatabaseContract.ExamTable.COL_SUBJECT + " TEXT NOT NULL, "
                + DatabaseContract.ExamTable.COL_DATE + " TEXT, "
                + DatabaseContract.ExamTable.COL_TIME + " TEXT, "
                + DatabaseContract.ExamTable.COL_ROOM + " TEXT, "
                + DatabaseContract.ExamTable.COL_SYLLABUS + " TEXT, "
                + DatabaseContract.ExamTable.COL_DAYS_REMAINING + " INTEGER DEFAULT 0, "
                + DatabaseContract.ExamTable.COL_COMPLETED + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + DatabaseContract.MarkTable.TABLE_NAME + " ("
                + DatabaseContract.MarkTable.COL_ID + " TEXT PRIMARY KEY, "
                + DatabaseContract.MarkTable.COL_SUBJECT + " TEXT NOT NULL, "
                + DatabaseContract.MarkTable.COL_ASSESSMENT + " TEXT NOT NULL, "
                + DatabaseContract.MarkTable.COL_SCORE + " REAL NOT NULL, "
                + DatabaseContract.MarkTable.COL_MAX_SCORE + " REAL NOT NULL, "
                + DatabaseContract.MarkTable.COL_DATE + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            onCreate(db);
        }
    }
}
