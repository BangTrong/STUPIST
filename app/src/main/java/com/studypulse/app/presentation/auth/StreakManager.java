package com.studypulse.app.presentation.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.ImageView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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

    private static String getCurrentUserKeySuffix() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getUid() != null && !user.getUid().trim().isEmpty()) {
            return "_" + user.getUid();
        }
        return "_guest";
    }

    private static String scopedKey(String baseKey) {
        return baseKey + getCurrentUserKeySuffix();
    }

    private static String getDefaultNameForCurrentUser() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            if (user.getDisplayName() != null && !user.getDisplayName().trim().isEmpty()) {
                return user.getDisplayName().trim();
            }
            if (user.getEmail() != null && user.getEmail().contains("@")) {
                String prefix = user.getEmail().substring(0, user.getEmail().indexOf('@')).trim();
                if (!prefix.isEmpty()) {
                    return prefix;
                }
            }
        }
        return "User";
    }

    public static int updateAndGetStreak(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String streakKey = scopedKey(KEY_STREAK);
        String lastLoginKey = scopedKey(KEY_LAST_LOGIN);

        int streak = prefs.getInt(streakKey, 0);
        long lastLogin = prefs.getLong(lastLoginKey, 0);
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

        prefs.edit().putInt(streakKey, streak).putLong(lastLoginKey, now).apply();
        return streak;
    }

    public static int getStreak(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(scopedKey(KEY_STREAK), 0);
    }

    public static int getDeckCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(scopedKey(KEY_DECK_COUNT), 0);
    }

    public static void setDeckCount(Context context, int count) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(scopedKey(KEY_DECK_COUNT), count).apply();
    }

    public static String getUserName(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String defaultName = getDefaultNameForCurrentUser();
        return prefs.getString(scopedKey(KEY_USER_NAME), defaultName);
    }

    public static void setUserName(Context context, String name) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(scopedKey(KEY_USER_NAME), name).apply();
    }

    public static String getUserBio(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(scopedKey(KEY_USER_BIO), "Learning a little every day");
    }

    public static void setUserBio(Context context, String bio) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(scopedKey(KEY_USER_BIO), bio).apply();
    }

    public static String getUserAvatar(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(scopedKey(KEY_USER_AVATAR), "avt4");
    }

    public static void setUserAvatar(Context context, String avatarUriOrName) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(scopedKey(KEY_USER_AVATAR), avatarUriOrName).apply();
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
        String finalName = (name != null && !name.trim().isEmpty()) ? name.trim() : getDefaultNameForCurrentUser();
        prefs.edit()
                .putInt(scopedKey(KEY_STREAK), 0)
                .putLong(scopedKey(KEY_LAST_LOGIN), 0)
                .putString(scopedKey(KEY_USER_NAME), finalName)
                .putInt(scopedKey(KEY_DECK_COUNT), 0)
                .putString(scopedKey(KEY_USER_BIO), "Learning a little every day")
                .putString(scopedKey(KEY_USER_AVATAR), "avt4")
                .apply();
    }
}