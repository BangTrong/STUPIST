package com.studypulse.app.data.repository;

import com.studypulse.app.data.local.dao.CardDao;
import com.studypulse.app.data.local.dao.DeckDao;
import com.studypulse.app.data.local.dao.ReviewLogDao;
import com.studypulse.app.data.local.dao.ReviewStateDao;
import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.data.local.entity.ReviewLogEntity;
import com.studypulse.app.data.local.entity.ReviewStateEntity;
import com.studypulse.app.data.model.CardItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CardRepositoryImpl implements CardRepository {
    private final CardDao cardDao;
    private final ReviewLogDao reviewLogDao;
    private final DeckDao deckDao;
    private final ReviewStateDao reviewStateDao;

    public CardRepositoryImpl(CardDao cardDao, ReviewLogDao reviewLogDao, DeckDao deckDao, ReviewStateDao reviewStateDao) {
        this.cardDao = cardDao;
        this.reviewLogDao = reviewLogDao;
        this.deckDao = deckDao;
        this.reviewStateDao = reviewStateDao;
    }

    @Override
    public List<Deck> getAllDecks() {
        if (deckDao.getAllDecks().isEmpty()) {
            Deck d1 = new Deck("English Vocabulary", "public");
            Deck d2 = new Deck("IT & Programming Terms", "public");
            deckDao.insert(d1);
            deckDao.insert(d2);
        }
        return deckDao.getAllDecks();
    }

    @Override
    public Deck getDeckById(int deckId) {
        List<Deck> decks = deckDao.getAllDecks();
        for (Deck d : decks) {
            if (d.getId() == deckId) {
                return d;
            }
        }
        return null;
    }

    @Override
    public List<CardItem> getCardsForReviewSession(int deckId, long nowTimestamp, int maxNewCardsPerDay) {
        // Fetch existing cards for this deck from Room DB
        List<Card> deckCards = cardDao.getCardsByDeckId(deckId);

        // Seed initial cards into Room DB if database has no cards at all
        if ((deckCards == null || deckCards.isEmpty()) && cardDao.getAllCards().isEmpty()) {
            int targetDeckId = Math.max(1, deckId);
            cardDao.insert(new Card(targetDeckId, "battery", "A device that supplies electrical energy.", "My brother needs a battery for his clock."));
            cardDao.insert(new Card(targetDeckId, "apple", "A round fruit with red or green skin and a firm, white interior.", "She ate a red apple for snack."));
            cardDao.insert(new Card(targetDeckId, "mountain", "A large natural elevation rising abruptly from the surrounding level.", "They climbed up the steep mountain."));
            cardDao.insert(new Card(targetDeckId, "ocean", "A very large expanse of sea divided geographically.", "Ships sail across the blue ocean."));
            cardDao.insert(new Card(targetDeckId, "knowledge", "Facts, information, and skills acquired through experience or education.", "Reading books expands your knowledge."));
            deckCards = cardDao.getCardsByDeckId(targetDeckId);
        }

        if (deckCards == null || deckCards.isEmpty()) {
            return new ArrayList<>();
        }

        // Map existing review states from ReviewStateDao
        List<ReviewStateEntity> existingStates = reviewStateDao.getByDeckId(deckId);
        Map<Integer, ReviewStateEntity> stateMap = new HashMap<>();
        if (existingStates != null) {
            for (ReviewStateEntity s : existingStates) {
                stateMap.put(s.cardId, s);
            }
        }

        List<CardItem> dueReviewItems = new ArrayList<>();
        List<CardItem> newItems = new ArrayList<>();

        for (Card c : deckCards) {
            ReviewStateEntity state = stateMap.get(c.getId());
            if (state == null) {
                state = reviewStateDao.getByCardId(c.getId());
            }
            if (state == null) {
                state = new ReviewStateEntity(c.getId());
                state.state = "NEW";
                reviewStateDao.save(state);
            }

            if ("NEW".equals(state.state)) {
                newItems.add(new CardItem(c, state));
            } else if (state.nextReviewDate <= nowTimestamp) {
                dueReviewItems.add(new CardItem(c, state));
            }
        }

        List<CardItem> sessionResult = new ArrayList<>(dueReviewItems);

        // Limit NEW cards to max 20 per day per deck
        long startOfDay = getStartOfDayTimestamp(nowTimestamp);
        int newReviewedToday = reviewLogDao.getNewCardsReviewedToday(deckId, startOfDay);
        int remainingNewAllowed = Math.max(0, maxNewCardsPerDay - newReviewedToday);

        if (remainingNewAllowed > 0 && !newItems.isEmpty()) {
            int countToAdd = Math.min(remainingNewAllowed, newItems.size());
            for (int i = 0; i < countToAdd; i++) {
                sessionResult.add(newItems.get(i));
            }
        }

        return sessionResult;
    }

    @Override
    public List<CardItem> getAllCardsForDeckSession(int deckId) {
        List<Card> deckCards = cardDao.getCardsByDeckId(deckId);
        if (deckCards == null || deckCards.isEmpty()) {
            return new ArrayList<>();
        }

        List<ReviewStateEntity> existingStates = reviewStateDao.getByDeckId(deckId);
        Map<Integer, ReviewStateEntity> stateMap = new HashMap<>();
        if (existingStates != null) {
            for (ReviewStateEntity s : existingStates) {
                stateMap.put(s.cardId, s);
            }
        }

        List<CardItem> result = new ArrayList<>();
        for (Card c : deckCards) {
            ReviewStateEntity state = stateMap.get(c.getId());
            if (state == null) {
                state = reviewStateDao.getByCardId(c.getId());
            }
            if (state == null) {
                state = new ReviewStateEntity(c.getId());
                state.state = "NEW";
                reviewStateDao.save(state);
            }
            result.add(new CardItem(c, state));
        }

        return result;
    }

    @Override
    public void saveReviewState(ReviewStateEntity reviewState) {
        if (reviewState != null) {
            reviewStateDao.save(reviewState);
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
