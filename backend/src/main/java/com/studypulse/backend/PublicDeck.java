package com.studypulse.backend;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class PublicDeck {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String ownerName;
    private int cardCount;

    protected PublicDeck() {
    }

    public PublicDeck(String name, String ownerName, int cardCount) {
        this.name = name;
        this.ownerName = ownerName;
        this.cardCount = cardCount;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getOwnerName() { return ownerName; }
    public int getCardCount() { return cardCount; }
}