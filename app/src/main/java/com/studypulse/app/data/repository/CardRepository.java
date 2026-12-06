package com.studypulse.app.data.repository;

import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.data.local.entity.ReviewLogEntity;
import com.studypulse.app.data.local.entity.ReviewStateEntity;
import com.studypulse.app.data.model.CardItem;

import java.util.List;

public interface CardRepository {
    List<Deck> getAllDecks();
    Deck getDeckById(int deckId);
    List<CardItem> getCardsForReviewSession(int deckId, long nowTimestamp, int maxNewCardsPerDay);
    List<CardItem> getAllCardsForDeckSession(int deckId);
    void saveReviewState(ReviewStateEntity reviewState);
    void logReview(ReviewLogEntity log);
    int getNewCardsReviewedToday(int deckId, long startOfDayTimestamp);
}
