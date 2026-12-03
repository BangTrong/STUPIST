package com.studypulse.app.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "decks")
public class Deck {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String userId; // Firebase UID of creator
    private String name;
    private String visibility;

    public Deck() {}

    public Deck(String name, String visibility) {
        this.name = name;
        this.visibility = visibility;
    }

    public Deck(String userId, String name, String visibility) {
        this.userId = userId;
        this.name = name;
        this.visibility = visibility;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }
}
