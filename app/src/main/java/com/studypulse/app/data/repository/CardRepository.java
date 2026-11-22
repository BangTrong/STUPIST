package com.studypulse.app.data.repository;

import com.studypulse.app.data.local.entity.CardEntity;
import com.studypulse.app.data.local.entity.DeckEntity;
import com.studypulse.app.data.local.entity.ReviewLogEntity;

import java.util.List;

public interface CardRepository {
    List<DeckEntity> getAllDecks();
    DeckEntity getDeckById(int deckId);
    List<CardEntity> getCardsForReviewSession(int deckId, long nowTimestamp, int maxNewCardsPerDay);
    void updateCard(CardEntity card);
    void logReview(ReviewLogEntity log);
    int getNewCardsReviewedToday(int deckId, long startOfDayTimestamp);
}
