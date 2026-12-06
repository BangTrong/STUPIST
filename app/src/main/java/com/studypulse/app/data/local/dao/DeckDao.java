package com.studypulse.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studypulse.app.data.local.entity.Deck;

import java.util.List;

@Dao
public interface DeckDao {

    @Insert
    long insert(Deck deck);

    @Query("SELECT * FROM decks")
    List<Deck> getAllDecks();

    @Query("SELECT * FROM decks WHERE userId = :userId")
    List<Deck> getAllDecksByUserId(String userId);

    @Update
    void update(Deck deck);

    @Delete
    void delete(Deck deck);
}