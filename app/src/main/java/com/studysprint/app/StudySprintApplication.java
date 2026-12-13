package com.studysprint.app;

import android.app.Application;

import com.studysprint.app.repository.StudyRepository;

/**
 * Application entry point initializing SQLite-backed StudyRepository once at startup.
 */
public class StudySprintApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        StudyRepository.init(this);
    }
}
