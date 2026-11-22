package com.studypulse.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.studypulse.app.data.local.entity.DeckEntity;

import java.util.List;

@Dao
public interface DeckDao {
    @Query("SELECT * FROM decks")
    List<DeckEntity> getAllDecks();

    @Query("SELECT * FROM decks WHERE id = :id")
    DeckEntity getDeckById(int id);

    @Insert
    void insertAll(List<DeckEntity> decks);

    @Insert
    long insert(DeckEntity deck);

    @Query("SELECT COUNT(*) FROM decks")
    int getDeckCount();
}
