package com.studypulse.app.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.studypulse.app.data.local.entity.ReviewStateEntity;

import java.util.List;

@Dao
public interface ReviewStateDao {

    @Query("SELECT * FROM review_states WHERE cardId = :cardId LIMIT 1")
    ReviewStateEntity getByCardId(int cardId);

    @Query("SELECT * FROM review_states " +
            "WHERE cardId IN (SELECT id FROM cards WHERE deckId = :deckId)")
    List<ReviewStateEntity> getByDeckId(int deckId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void save(ReviewStateEntity reviewState);
}
