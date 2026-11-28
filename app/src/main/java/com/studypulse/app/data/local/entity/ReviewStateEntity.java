package com.studypulse.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "review_states",
        foreignKeys = @ForeignKey(
                entity = Card.class,
                parentColumns = "id",
                childColumns = "cardId",
                onDelete = ForeignKey.CASCADE
        )
)
public class ReviewStateEntity {

    @PrimaryKey
    public int cardId;

    @NonNull
    public String state = "NEW";

    public int repetitions = 0;
    public int interval = 1;
    public double easeFactor = 2.5;
    public long nextReviewDate = 0;
    public long lastReviewedDate = 0;

    public ReviewStateEntity() {}

    @Ignore
    public ReviewStateEntity(int cardId) {
        this.cardId = cardId;
    }
}