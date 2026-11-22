package com.studypulse.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.studypulse.app.data.local.dao.CardDao;
import com.studypulse.app.data.local.dao.DeckDao;
import com.studypulse.app.data.local.dao.ReviewLogDao;
import com.studypulse.app.data.local.entity.CardEntity;
import com.studypulse.app.data.local.entity.DeckEntity;
import com.studypulse.app.data.local.entity.ReviewLogEntity;

@Database(entities = {CardEntity.class, ReviewLogEntity.class, DeckEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract CardDao cardDao();
    public abstract ReviewLogDao reviewLogDao();
    public abstract DeckDao deckDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "studypulse.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
