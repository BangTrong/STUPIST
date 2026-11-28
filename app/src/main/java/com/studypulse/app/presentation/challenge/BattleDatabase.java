package com.studypulse.app.presentation.challenge;

import android.content.Context;

import com.studypulse.app.data.local.AppDatabase;

/**
 * Battle không tạo database riêng.
 * Dùng chung AppDatabase (studypulse_database) của nhóm.
 */
public final class BattleDatabase {

    private BattleDatabase() {
    }

    public static AppDatabase get(Context context) {
        return AppDatabase.getInstance(context.getApplicationContext());
    }
}