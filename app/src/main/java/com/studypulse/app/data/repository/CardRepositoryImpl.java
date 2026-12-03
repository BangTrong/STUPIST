
package com.studypulse.app.data.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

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

    public CardRepositoryImpl(
            CardDao cardDao,
            ReviewLogDao reviewLogDao,
            DeckDao deckDao,
            ReviewStateDao reviewStateDao
    ) {
        this.cardDao = cardDao;
        this.reviewLogDao = reviewLogDao;
        this.deckDao = deckDao;
        this.reviewStateDao = reviewStateDao;
    }

    // Lấy Firebase UID của tài khoản hiện tại
    private String getCurrentUserId() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return null;
        }

        return user.getUid();
    }

    // Lấy danh sách Deck của tài khoản hiện tại
    @Override
    public List<Deck> getAllDecks() {

        String userId = getCurrentUserId();

        if (userId == null) {
            return new ArrayList<>();
        }

        List<Deck> decks =
                deckDao.getAllDecksByUserId(userId);

        // Tạo Deck mẫu nếu tài khoản chưa có Deck nào
        if (decks == null || decks.isEmpty()) {

            Deck d1 = new Deck(
                    "English Vocabulary",
                    "public",
                    userId
            );

            Deck d2 = new Deck(
                    "IT & Programming Terms",
                    "public",
                    userId
            );

            deckDao.insert(d1);
            deckDao.insert(d2);
        }

        return deckDao.getAllDecksByUserId(userId);
    }

    // Lấy Deck theo ID, chỉ tìm trong Deck của tài khoản hiện tại
    @Override
    public Deck getDeckById(int deckId) {

        String userId = getCurrentUserId();

        if (userId == null) {
            return null;
        }

        List<Deck> decks =
                deckDao.getAllDecksByUserId(userId);

        for (Deck deck : decks) {

            if (deck.getId() == deckId) {
                return deck;
            }
        }

        return null;
    }

    // Lấy Card cho phiên ôn tập
    @Override
    public List<CardItem> getCardsForReviewSession(
            int deckId,
            long nowTimestamp,
            int maxNewCardsPerDay
    ) {

        // Lấy Card thuộc Deck
        List<Card> deckCards =
                cardDao.getCardsByDeckId(deckId);

        // Tạo dữ liệu Card mẫu nếu database chưa có Card nào
        if ((deckCards == null || deckCards.isEmpty())
                && cardDao.getAllCards().isEmpty()) {

            int targetDeckId = Math.max(1, deckId);

            cardDao.insert(new Card(
                    targetDeckId,
                    "battery",
                    "A device that supplies electrical energy.",
                    "My brother needs a battery for his clock."
            ));

            cardDao.insert(new Card(
                    targetDeckId,
                    "apple",
                    "A round fruit with red or green skin and a firm, white interior.",
                    "She ate a red apple for snack."
            ));

            cardDao.insert(new Card(
                    targetDeckId,
                    "mountain",
                    "A large natural elevation rising abruptly from the surrounding level.",
                    "They climbed up the steep mountain."
            ));

            cardDao.insert(new Card(
                    targetDeckId,
                    "ocean",
                    "A very large expanse of sea divided geographically.",
                    "Ships sail across the blue ocean."
            ));

            cardDao.insert(new Card(
                    targetDeckId,
                    "knowledge",
                    "Facts, information, and skills acquired through experience or education.",
                    "Reading books expands your knowledge."
            ));

            deckCards =
                    cardDao.getCardsByDeckId(targetDeckId);
        }

        if (deckCards == null || deckCards.isEmpty()) {
            return new ArrayList<>();
        }

        // Lấy trạng thái ôn tập của các Card
        List<ReviewStateEntity> existingStates =
                reviewStateDao.getByDeckId(deckId);

        Map<Integer, ReviewStateEntity> stateMap =
                new HashMap<>();

        if (existingStates != null) {

            for (ReviewStateEntity state : existingStates) {
                stateMap.put(state.cardId, state);
            }
        }

        List<CardItem> dueReviewItems =
                new ArrayList<>();

        List<CardItem> newItems =
                new ArrayList<>();

        for (Card card : deckCards) {

            ReviewStateEntity state =
                    stateMap.get(card.getId());

            if (state == null) {
                state = reviewStateDao.getByCardId(card.getId());
            }

            if (state == null) {

                state = new ReviewStateEntity(card.getId());
                state.state = "NEW";

                reviewStateDao.save(state);
            }

            if ("NEW".equals(state.state)) {

                newItems.add(new CardItem(card, state));

            } else if (state.nextReviewDate <= nowTimestamp) {

                dueReviewItems.add(new CardItem(card, state));
            }
        }

        List<CardItem> sessionResult =
                new ArrayList<>(dueReviewItems);

        // Giới hạn số Card mới được học mỗi ngày
        long startOfDay =
                getStartOfDayTimestamp(nowTimestamp);

        int newReviewedToday =
                reviewLogDao.getNewCardsReviewedToday(
                        deckId,
                        startOfDay
                );

        int remainingNewAllowed =
                Math.max(
                        0,
                        maxNewCardsPerDay - newReviewedToday
                );

        if (remainingNewAllowed > 0 && !newItems.isEmpty()) {

            int countToAdd =
                    Math.min(
                            remainingNewAllowed,
                            newItems.size()
                    );

            for (int i = 0; i < countToAdd; i++) {
                sessionResult.add(newItems.get(i));
            }
        }

        return sessionResult;
    }

    // Lấy toàn bộ Card trong Deck cho phiên học
    @Override
    public List<CardItem> getAllCardsForDeckSession(int deckId) {

        List<Card> deckCards =
                cardDao.getCardsByDeckId(deckId);

        if (deckCards == null || deckCards.isEmpty()) {
            return new ArrayList<>();
        }

        List<ReviewStateEntity> existingStates =
                reviewStateDao.getByDeckId(deckId);

        Map<Integer, ReviewStateEntity> stateMap =
                new HashMap<>();

        if (existingStates != null) {

            for (ReviewStateEntity state : existingStates) {
                stateMap.put(state.cardId, state);
            }
        }

        List<CardItem> result =
                new ArrayList<>();

        for (Card card : deckCards) {

            ReviewStateEntity state =
                    stateMap.get(card.getId());

            if (state == null) {
                state = reviewStateDao.getByCardId(card.getId());
            }

            if (state == null) {

                state = new ReviewStateEntity(card.getId());
                state.state = "NEW";

                reviewStateDao.save(state);
            }

            result.add(new CardItem(card, state));
        }

        return result;
    }

    // Lưu trạng thái ôn tập
    @Override
    public void saveReviewState(ReviewStateEntity reviewState) {

        if (reviewState != null) {
            reviewStateDao.save(reviewState);
        }
    }

    // Lưu lịch sử ôn tập
    @Override
    public void logReview(ReviewLogEntity log) {

        if (log != null) {
            reviewLogDao.insert(log);
        }
    }

    // Lấy số Card mới đã ôn trong ngày
    @Override
    public int getNewCardsReviewedToday(
            int deckId,
            long startOfDayTimestamp
    ) {

        return reviewLogDao.getNewCardsReviewedToday(
                deckId,
                startOfDayTimestamp
        );
    }

    // Lấy thời điểm bắt đầu ngày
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
