package com.studypulse.app.data.repository;

import com.studypulse.app.data.local.dao.CardDao;
import com.studypulse.app.data.local.dao.ReviewLogDao;
import com.studypulse.app.data.local.entity.CardEntity;
import com.studypulse.app.data.local.entity.ReviewLogEntity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CardRepositoryImpl implements CardRepository {
    private final CardDao cardDao;
    private final ReviewLogDao reviewLogDao;

    public CardRepositoryImpl(CardDao cardDao, ReviewLogDao reviewLogDao) {
        this.cardDao = cardDao;
        this.reviewLogDao = reviewLogDao;
    }

    @Override
    public List<CardEntity> getCardsForReviewSession(int deckId, long nowTimestamp, int maxNewCardsPerDay) {
        // Auto-populate default cards if deck is completely empty on first launch
        if (cardDao.getCardCountByDeck(deckId) == 0) {
            List<CardEntity> sampleCards = new ArrayList<>();
            sampleCards.add(new CardEntity(deckId, "battery", "A device that supplies electrical energy.", "My brother needs a battery for his clock."));
            sampleCards.add(new CardEntity(deckId, "apple", "A round fruit with red or green skin and a firm, white interior.", "She ate a red apple for snack."));
            sampleCards.add(new CardEntity(deckId, "mountain", "A large natural elevation rising abruptly from the surrounding level.", "They climbed up the steep mountain."));
            sampleCards.add(new CardEntity(deckId, "ocean", "A very large expanse of sea divided geographically.", "Ships sail across the blue ocean."));
            sampleCards.add(new CardEntity(deckId, "knowledge", "Facts, information, and skills acquired through experience or education.", "Reading books expands your knowledge."));
            cardDao.insertAll(sampleCards);
        }

        List<CardEntity> result = new ArrayList<>();

        // 1. Get DUE review cards (no daily limit on review cards)
        List<CardEntity> dueReviewCards = cardDao.getDueReviewCardsByDeck(deckId, nowTimestamp);
        if (dueReviewCards != null && !dueReviewCards.isEmpty()) {
            result.addAll(dueReviewCards);
        }

        // 2. Get NEW cards up to daily limit (TT-05)
        long startOfDay = getStartOfDayTimestamp(nowTimestamp);
        int newReviewedToday = reviewLogDao.getNewCardsReviewedToday(deckId, startOfDay);
        int remainingNewAllowed = Math.max(0, maxNewCardsPerDay - newReviewedToday);

        if (remainingNewAllowed > 0) {
            List<CardEntity> newCards = cardDao.getNewCardsByDeck(deckId);
            if (newCards != null && !newCards.isEmpty()) {
                int countToAdd = Math.min(remainingNewAllowed, newCards.size());
                for (int i = 0; i < countToAdd; i++) {
                    result.add(newCards.get(i));
                }
            }
        }

        return result;
    }

    @Override
    public void updateCard(CardEntity card) {
        if (card != null) {
            cardDao.update(card);
        }
    }

    @Override
    public void logReview(ReviewLogEntity log) {
        if (log != null) {
            reviewLogDao.insert(log);
        }
    }

    @Override
    public int getNewCardsReviewedToday(int deckId, long startOfDayTimestamp) {
        return reviewLogDao.getNewCardsReviewedToday(deckId, startOfDayTimestamp);
    }

    private long getStartOfDayTimestamp(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
