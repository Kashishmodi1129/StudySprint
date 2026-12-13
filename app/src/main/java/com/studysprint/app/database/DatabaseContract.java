package com.studysprint.app.database;

/**
 * Defines SQLite database name, version, table names, and column contracts.
 */
public final class DatabaseContract {
    private DatabaseContract() {}

    public static final String DATABASE_NAME = "studysprint.db";
    public static final int DATABASE_VERSION = 2;

    public static final class ProfileTable {
        public static final String TABLE_NAME = "student_profile";
        public static final String COL_ID = "id";
        public static final String COL_NAME = "student_name";
        public static final String COL_TERM = "academic_term";
        public static final String COL_GOAL_HOURS = "daily_goal_hours";
        public static final String COL_NOTIFICATIONS = "notifications_enabled";
        public static final String COL_DAILY_REMINDER = "daily_reminder_enabled";
    }

    public static final class TaskTable {
        public static final String TABLE_NAME = "study_tasks";
        public static final String COL_ID = "id";
        public static final String COL_TITLE = "title";
        public static final String COL_SUBJECT = "subject";
        public static final String COL_CHAPTER = "chapter_topic";
        public static final String COL_PROFESSOR = "professor";
        public static final String COL_START_TIME = "start_time";
        public static final String COL_END_TIME = "end_time";
        public static final String COL_DATE_ISO = "date_iso";
        public static final String COL_TASK_TYPE = "task_type";
        public static final String COL_STATUS = "status";
        public static final String COL_PRIORITY = "priority";
        public static final String COL_NOTES = "notes";
        public static final String COL_THEME_INDEX = "card_theme_index";
    }

    public static final class AssignmentTable {
        public static final String TABLE_NAME = "assignments";
        public static final String COL_ID = "id";
        public static final String COL_TITLE = "title";
        public static final String COL_SUBJECT = "subject";
        public static final String COL_PRIORITY = "priority";
        public static final String COL_DUE_DATE = "due_date_display";
        public static final String COL_DUE_TIME = "due_time_display";
        public static final String COL_DATE_ISO = "date_iso";
        public static final String COL_COMPLETED = "completed";
        public static final String COL_DESCRIPTION = "description";
    }

    public static final class SubjectTable {
        public static final String TABLE_NAME = "subjects";
        public static final String COL_ID = "id";
        public static final String COL_NAME = "name";
        public static final String COL_CODE = "code";
        public static final String COL_PROFESSOR = "professor";
        public static final String COL_CREDITS = "credits";
        public static final String COL_THEME_INDEX = "card_theme_index";
    }

    public static final class ExamTable {
        public static final String TABLE_NAME = "exams";
        public static final String COL_ID = "id";
        public static final String COL_TITLE = "title";
        public static final String COL_SUBJECT = "subject";
        public static final String COL_DATE = "date_display";
        public static final String COL_TIME = "time_display";
        public static final String COL_ROOM = "room";
        public static final String COL_SYLLABUS = "syllabus";
        public static final String COL_DAYS_REMAINING = "days_remaining";
        public static final String COL_COMPLETED = "completed";
    }

    public static final class MarkTable {
        public static final String TABLE_NAME = "marks";
        public static final String COL_ID = "id";
        public static final String COL_SUBJECT = "subject";
        public static final String COL_ASSESSMENT = "assessment_title";
        public static final String COL_SCORE = "score_obtained";
        public static final String COL_MAX_SCORE = "max_score";
        public static final String COL_DATE = "date_display";
    }
}
