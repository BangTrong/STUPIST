package com.studypulse.app.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.studypulse.app.data.local.dao.CardDao;
import com.studypulse.app.data.local.dao.DeckDao;
import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.Deck;

@Database(
        entities = {Deck.class, Card.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract DeckDao deckDao();

    public abstract CardDao cardDao();
}