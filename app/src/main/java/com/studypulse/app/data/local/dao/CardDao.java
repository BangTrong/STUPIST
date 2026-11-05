package com.studypulse.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studypulse.app.data.local.entity.CardEntity;

import java.util.List;

@Dao
public interface CardDao {
    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    List<CardEntity> getAllCardsByDeck(int deckId);

    @Query("SELECT * FROM cards WHERE deckId = :deckId AND state = 'NEW' ORDER BY id ASC")
    List<CardEntity> getNewCardsByDeck(int deckId);

    @Query("SELECT * FROM cards WHERE deckId = :deckId AND state != 'NEW' AND nextReviewDate <= :now ORDER BY nextReviewDate ASC")
    List<CardEntity> getDueReviewCardsByDeck(int deckId, long now);

    @Insert
    void insertAll(List<CardEntity> cards);

    @Insert
    long insert(CardEntity card);

    @Update
    void update(CardEntity card);

    @Query("SELECT COUNT(*) FROM cards WHERE deckId = :deckId")
    int getCardCountByDeck(int deckId);
}
