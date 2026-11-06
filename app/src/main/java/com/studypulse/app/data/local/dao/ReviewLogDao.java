package com.studypulse.app.data.local.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.studypulse.app.data.local.entity.ReviewLogEntity;
@Dao
public interface ReviewLogDao {
    @Insert
    void insert(ReviewLogEntity log);
    @Query("SELECT COUNT(*) FROM review_logs WHERE deckId = :deckId AND cardState = 'NEW' AND reviewTimestamp >= :startOfDayTimestamp")
    int getNewCardsReviewedToday(int deckId, long startOfDayTimestamp);
}
