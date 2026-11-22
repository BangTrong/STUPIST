package com.studypulse.app.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "decks")
public class DeckEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;

    public DeckEntity() {}

    public DeckEntity(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public DeckEntity(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
}
