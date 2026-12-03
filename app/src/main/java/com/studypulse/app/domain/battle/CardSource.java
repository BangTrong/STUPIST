package com.studypulse.app.domain.battle;

import java.util.List;

/**
 * Where Practice gets its cards. Called on a background thread (Room forbids main thread).
 * Implementations: SampleCardSource (now) and RepositoryCardSource (real Room data, finish TH-02).
 */
public interface CardSource {
    List<QuizCard> loadCards(long deckId);
}
