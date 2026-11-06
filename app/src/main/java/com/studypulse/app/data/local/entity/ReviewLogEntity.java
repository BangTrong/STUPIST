package com.studypulse.app.data.local.entity;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "review_logs")
public class ReviewLogEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int cardId;
    public int deckId;
    public int rating;
    public String cardState;
    public long reviewTimestamp;
    public ReviewLogEntity() {}
    public ReviewLogEntity(int cardId, int deckId, int rating, String cardState, long reviewTimestamp) {
        this.cardId = cardId;
        this.deckId = deckId;
        this.rating = rating;
        this.cardState = cardState;
        this.reviewTimestamp = reviewTimestamp;
    }
}
