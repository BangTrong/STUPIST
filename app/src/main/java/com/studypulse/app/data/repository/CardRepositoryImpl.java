package com.studypulse.app.data.repository;

import com.studypulse.app.data.local.dao.CardDao;
import com.studypulse.app.data.local.dao.DeckDao;
import com.studypulse.app.data.local.dao.ReviewLogDao;
import com.studypulse.app.data.local.entity.CardEntity;
import com.studypulse.app.data.local.entity.DeckEntity;
import com.studypulse.app.data.local.entity.ReviewLogEntity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CardRepositoryImpl implements CardRepository {
    private final CardDao cardDao;
    private final ReviewLogDao reviewLogDao;
    private final DeckDao deckDao;

    public CardRepositoryImpl(CardDao cardDao, ReviewLogDao reviewLogDao, DeckDao deckDao) {
        this.cardDao = cardDao;
        this.reviewLogDao = reviewLogDao;
        this.deckDao = deckDao;
    }

    @Override
    public List<DeckEntity> getAllDecks() {
        if (deckDao.getDeckCount() == 0) {
            List<DeckEntity> defaultDecks = new ArrayList<>();
            defaultDecks.add(new DeckEntity(1, "English Vocabulary", "Bộ từ vựng tiếng Anh giao tiếp thông dụng"));
            defaultDecks.add(new DeckEntity(2, "IT & Programming Terms", "Bộ thuật ngữ Lập trình & Công nghệ thông tin"));
            deckDao.insertAll(defaultDecks);
        }
        return deckDao.getAllDecks();
    }

    @Override
    public DeckEntity getDeckById(int deckId) {
        return deckDao.getDeckById(deckId);
    }

    @Override
    public List<CardEntity> getCardsForReviewSession(int deckId, long nowTimestamp, int maxNewCardsPerDay) {
        // Auto-populate default cards if deck is completely empty on first launch
        if (cardDao.getCardCountByDeck(deckId) == 0) {
            List<CardEntity> sampleCards = new ArrayList<>();
            if (deckId == 1) {
                sampleCards.add(new CardEntity(1, "battery", "A device that supplies electrical energy.", "My brother needs a battery for his clock."));
                sampleCards.add(new CardEntity(1, "apple", "A round fruit with red or green skin and a firm, white interior.", "She ate a red apple for snack."));
                sampleCards.add(new CardEntity(1, "mountain", "A large natural elevation rising abruptly from the surrounding level.", "They climbed up the steep mountain."));
                sampleCards.add(new CardEntity(1, "ocean", "A very large expanse of sea divided geographically.", "Ships sail across the blue ocean."));
                sampleCards.add(new CardEntity(1, "knowledge", "Facts, information, and skills acquired through experience or education.", "Reading books expands your knowledge."));
            } else {
                sampleCards.add(new CardEntity(deckId, "algorithm", "A process or set of rules to be followed in calculations.", "The search algorithm runs quickly."));
                sampleCards.add(new CardEntity(deckId, "database", "An organized collection of structured information or data.", "User data is stored in the Room database."));
                sampleCards.add(new CardEntity(deckId, "variable", "A data item whose value can change during execution.", "Define a local variable in Kotlin."));
                sampleCards.add(new CardEntity(deckId, "inheritance", "Mechanism of basing an object or class upon another object.", "Java supports single class inheritance."));
                sampleCards.add(new CardEntity(deckId, "polymorphism", "The ability of an object to take on many forms.", "Polymorphism allows interface flexibility."));
            }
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
