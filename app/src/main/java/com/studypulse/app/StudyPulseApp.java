package com.studypulse.app;

import android.app.Application;

import com.studypulse.app.presentation.auth.ThemeManager;

public class StudyPulseApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
    }
}