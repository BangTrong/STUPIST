package com.studypulse.backend;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int level;
    private int rp;

    protected Player() {
    }

    public Player(String name, int level, int rp) {
        this.name = name;
        this.level = level;
        this.rp = rp;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getLevel() { return level; }
    public int getRp() { return rp; }
    public void setRp(int rp) { this.rp = rp; }
}