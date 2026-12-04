package com.studypulse.app.domain.battle;

/**
 * Minimal card model used by Practice. Keeps domain/battle independent from Room.
 * Convert a CardEntity to this class in RepositoryCardSource.
 */
public class QuizCard {
    private final String front;
    private final String back;

    public QuizCard(String front, String back) {
        this.front = front;
        this.back = back;
    }

    public String getFront() {
        return front;
    }

    public String getBack() {
        return back;
    }
}
