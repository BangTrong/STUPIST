
package com.studypulse.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.studypulse.app.data.local.dao.CardDao;
import com.studypulse.app.data.local.dao.DeckDao;
import com.studypulse.app.data.local.dao.ReviewLogDao;
import com.studypulse.app.data.local.dao.ReviewStateDao;
import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.data.local.entity.ReviewLogEntity;
import com.studypulse.app.data.local.entity.ReviewStateEntity;

@Database(
        entities = {
                Deck.class,
                Card.class,
                ReviewLogEntity.class,
                ReviewStateEntity.class
        },
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract DeckDao deckDao();

    public abstract CardDao cardDao();

    public abstract ReviewLogDao reviewLogDao();

    public abstract ReviewStateDao reviewStateDao();

    // Migration 1 -> 2
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_logs` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`cardId` INTEGER NOT NULL, " +
                            "`deckId` INTEGER NOT NULL, " +
                            "`rating` INTEGER NOT NULL, " +
                            "`cardState` TEXT, " +
                            "`reviewTimestamp` INTEGER NOT NULL)"
            );

            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `review_states` (" +
                            "`cardId` INTEGER NOT NULL, " +
                            "`state` TEXT NOT NULL, " +
                            "`repetitions` INTEGER NOT NULL, " +
                            "`interval` INTEGER NOT NULL, " +
                            "`easeFactor` REAL NOT NULL, " +
                            "`nextReviewDate` INTEGER NOT NULL, " +
                            "`lastReviewedDate` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`cardId`), " +
                            "FOREIGN KEY(`cardId`) REFERENCES `cards`(`id`) " +
                            "ON UPDATE NO ACTION ON DELETE CASCADE)"
            );
        }
    };

    // Migration 2 -> 3
    // Them userId vao Deck
    public static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "ALTER TABLE `decks` " +
                            "ADD COLUMN `userId` TEXT"
            );
        }
    };

    public static AppDatabase getInstance(Context context) {

        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {

                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "studypulse_database"
                            )
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3
                            )
                            .build();
                }
            }
        }

        return INSTANCE;
    }
}
