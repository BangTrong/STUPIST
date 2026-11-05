package com.studypulse.app.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cards")
public class CardEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int deckId;
    public String front;
    public String meaning;
    public String example;
    public String state;
    public int repetitions;
    public int interval;
    public double easeFactor;
    public long nextReviewDate;
    public long lastReviewedDate;
    public long createdDate;

    public CardEntity() {}

    public CardEntity(int deckId, String front, String meaning, String example) {
        this.deckId = deckId;
        this.front = front;
        this.meaning = meaning;
        this.example = example;
        this.state = "NEW";
        this.repetitions = 0;
        this.interval = 1;
        this.easeFactor = 2.5;
        this.nextReviewDate = System.currentTimeMillis();
        this.lastReviewedDate = 0;
        this.createdDate = System.currentTimeMillis();
    }
}
