package com.studypulse.app.domain.spacedrepetition;

import com.studypulse.app.data.local.entity.CardEntity;

public class SM2Algorithm {
    public static final int AGAIN = 1;
    public static final int HARD = 2;
    public static final int GOOD = 3;
    public static final int EASY = 4;

    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000L;

    /**
     * Calculates updated card state and next review interval according to SM-2 algorithm.
     * @param card the card to review
     * @param rating rating given by user (1=Again, 2=Hard, 3=Good, 4=Easy)
     * @param nowTimestamp current timestamp in millis
     * @return updated CardEntity
     */
    public static CardEntity calculateNextReview(CardEntity card, int rating, long nowTimestamp) {
        if (card == null) return null;

        int repetitions = card.repetitions;
        int interval = card.interval;
        double easeFactor = card.easeFactor;

        switch (rating) {
            case AGAIN:
                repetitions = 0;
                interval = 1;
                easeFactor = Math.max(1.3, easeFactor - 0.2);
                card.state = "LEARNING";
                break;

            case HARD:
                repetitions = repetitions + 1;
                interval = Math.max(1, (int) Math.round(interval * 1.2));
                easeFactor = Math.max(1.3, easeFactor - 0.15);
                card.state = "REVIEW";
                break;

            case GOOD:
                if (repetitions == 0) {
                    interval = 1;
                } else if (repetitions == 1) {
                    interval = 6;
                } else {
                    interval = (int) Math.round(interval * easeFactor);
                }
                repetitions = repetitions + 1;
                easeFactor = Math.max(1.3, easeFactor + 0.1);
                card.state = "REVIEW";
                break;

            case EASY:
                if (repetitions == 0) {
                    interval = 4;
                } else if (repetitions == 1) {
                    interval = 6;
                } else {
                    interval = (int) Math.round(interval * easeFactor * 1.3);
                }
                repetitions = repetitions + 1;
                easeFactor = Math.max(1.3, easeFactor + 0.15);
                card.state = "REVIEW";
                break;
        }

        card.repetitions = repetitions;
        card.interval = interval;
        card.easeFactor = easeFactor;
        card.lastReviewedDate = nowTimestamp;
        card.nextReviewDate = nowTimestamp + (interval * ONE_DAY_MS);

        return card;
    }
}
