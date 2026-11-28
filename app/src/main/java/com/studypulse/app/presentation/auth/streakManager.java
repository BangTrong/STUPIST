package com.studypulse.app.presentation.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.ImageView;

import com.studypulse.app.R;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class StreakManager {
    private static final String PREF_NAME = "StreakPrefs";
    private static final String KEY_STREAK = "streak_count";
    private static final String KEY_LAST_LOGIN = "last_login_timestamp";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_DECK_COUNT = "deck_count";
    private static final String KEY_USER_BIO = "user_bio";
    private static final String KEY_USER_AVATAR = "user_avatar_uri";

    public static int updateAndGetStreak(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int streak = prefs.getInt(KEY_STREAK, 0);
        long lastLogin = prefs.getLong(KEY_LAST_LOGIN, 0);
        long now = System.currentTimeMillis();

        if (lastLogin == 0) {
            return streak;
        }

        long diffInMillis = now - lastLogin;
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);

        Calendar lastCal = Calendar.getInstance();
        lastCal.setTimeInMillis(lastLogin);
        Calendar nowCal = Calendar.getInstance();
        nowCal.setTimeInMillis(now);

        boolean sameDay = lastCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                lastCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR);

        if (sameDay) {
            return streak;
        }

        lastCal.add(Calendar.DAY_OF_YEAR, 1);
        boolean isYesterday = lastCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                lastCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR);

        if (isYesterday) {
            streak++;
        } else if (diffInDays >= 2) {
            streak = 0;
        } else {
            streak = 1;
        }

        prefs.edit().putInt(KEY_STREAK, streak).putLong(KEY_LAST_LOGIN, now).apply();
        return streak;
    }

    public static int getStreak(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_STREAK, 0);
    }

    public static int getDeckCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_DECK_COUNT, 0);
    }

    public static void setDeckCount(Context context, int count) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_DECK_COUNT, count).apply();
    }

    public static String getUserName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_NAME, "Alex Nguyen");
    }

    public static void setUserName(Context context, String name) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    public static String getUserBio(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_BIO, "Learning a little every day");
    }

    public static void setUserBio(Context context, String bio) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_BIO, bio).apply();
    }

    public static String getUserAvatar(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_AVATAR, "avt4");
    }

    public static void setUserAvatar(Context context, String avatarUriOrName) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_AVATAR, avatarUriOrName).apply();
    }

    public static void loadUserAvatar(Context context, ImageView imageView) {
        if (imageView == null || context == null) return;
        String avatarStr = getUserAvatar(context);
        if (avatarStr == null || avatarStr.isEmpty()) {
            imageView.setImageResource(R.drawable.avt4);
            return;
        }

        if (avatarStr.startsWith("content://") || avatarStr.startsWith("file://")) {
            try {
                imageView.setImageURI(Uri.parse(avatarStr));
            } catch (Exception e) {
                imageView.setImageResource(R.drawable.avt4);
            }
        } else {
            int resId = context.getResources().getIdentifier(avatarStr, "drawable", context.getPackageName());
            if (resId != 0) {
                imageView.setImageResource(resId);
            } else {
                imageView.setImageResource(R.drawable.avt4);
            }
        }
    }

    public static void resetNewUser(Context context, String name) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putInt(KEY_STREAK, 0)
                .putLong(KEY_LAST_LOGIN, 0)
                .putString(KEY_USER_NAME, name)
                .putInt(KEY_DECK_COUNT, 0)
                .putString(KEY_USER_BIO, "Learning a little every day")
                .putString(KEY_USER_AVATAR, "avt4")
                .apply();
    }
    public static void a(){

    }
}
