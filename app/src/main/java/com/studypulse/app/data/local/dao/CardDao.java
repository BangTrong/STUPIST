package com.studypulse.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studypulse.app.data.local.entity.Card;

import java.util.List;

@Dao
public interface CardDao {

    @Insert
    void insert(Card card);

    @Query("SELECT * FROM cards")
    List<Card> getAllCards();

    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    List<Card> getCardsByDeckId(int deckId);

    @Update
    void update(Card card);

    @Delete
    void delete(Card card);

    @Query("DELETE FROM cards WHERE deckId = :deckId")
    void deleteCardsByDeckId(int deckId);
}