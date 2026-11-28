package com.studypulse.app.domain.spacedrepetition;

import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.ReviewStateEntity;

public class SM2Algorithm {
    public static final int AGAIN = 1;
    public static final int HARD = 2;
    public static final int GOOD = 3;
    public static final int EASY = 4;

    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000L;

    /**
     * Determines whether a card with the given rating should be re-queued in the current session.
     * @param rating user rating (1=Again, 2=Hard, 3=Good, 4=Easy)
     * @return true if rating is AGAIN or HARD, false otherwise.
     */
    public static boolean isRepeatInSession(int rating) {
        return rating == AGAIN || rating == HARD;
    }

    /**
     * Calculates a length/complexity scaling factor based on word length.
     * Longer words/phrases get scaled to larger interval steps.
     * @param card the card
     * @return factor multiplier (1.0 to 1.8)
     */
    public static double getLengthFactor(Card card) {
        if (card == null || card.getFront() == null) return 1.0;
        int length = card.getFront().trim().length();
        if (length <= 5) return 1.0;
        if (length <= 10) return 1.2;
        if (length <= 15) return 1.5;
        return 1.8;
    }

    /**
     * Calculates dynamic interval display text for each button based on card's SM-2 state and word length.
     * @param card current card
     * @param reviewState current SM-2 review state
     * @param rating target rating button (1=Again, 2=Hard, 3=Good, 4=Easy)
     * @return formatted interval label string (e.g., "<10m", "2d", "5d", "8d")
     */
    public static String getIntervalText(Card card, ReviewStateEntity reviewState, int rating) {
        if (rating == AGAIN) {
            return "<10m";
        }

        double lengthFactor = getLengthFactor(card);
        int repetitions = (reviewState != null) ? reviewState.repetitions : 0;
        int currentInterval = (reviewState != null) ? Math.max(1, reviewState.interval) : 1;
        double easeFactor = (reviewState != null) ? Math.max(1.3, reviewState.easeFactor) : 2.5;

        int baseDays = 1;

        switch (rating) {
            case HARD:
                if (repetitions == 0) {
                    baseDays = 2;
                } else {
                    baseDays = Math.max(1, (int) Math.round(currentInterval * 1.2));
                }
                break;

            case GOOD:
                if (repetitions == 0) {
                    baseDays = 3;
                } else if (repetitions == 1) {
                    baseDays = 6;
                } else {
                    baseDays = (int) Math.round(currentInterval * easeFactor);
                }
                break;

            case EASY:
                if (repetitions == 0) {
                    baseDays = 5;
                } else if (repetitions == 1) {
                    baseDays = 7;
                } else {
                    baseDays = (int) Math.round(currentInterval * easeFactor * 1.3);
                }
                break;
        }

        int finalDays = (int) Math.round(baseDays * lengthFactor);
        if (finalDays < 1) finalDays = 1;

        return finalDays + "d";
    }

    public static String getIntervalText(ReviewStateEntity reviewState, int rating) {
        return getIntervalText(null, reviewState, rating);
    }

    /**
     * Calculates updated card review state and next review interval according to SM-2 algorithm with word length scaling.
     * @param card the card
     * @param reviewState the review state entity for the card
     * @param rating rating given by user (1=Again, 2=Hard, 3=Good, 4=Easy)
     * @param nowTimestamp current timestamp in millis
     * @return updated ReviewStateEntity
     */
    public static ReviewStateEntity calculateNextReview(Card card, ReviewStateEntity reviewState, int rating, long nowTimestamp) {
        if (reviewState == null) return null;

        double lengthFactor = getLengthFactor(card);
        int repetitions = reviewState.repetitions;
        int interval = reviewState.interval;
        double easeFactor = reviewState.easeFactor;

        switch (rating) {
            case AGAIN:
                repetitions = 0;
                interval = 1;
                easeFactor = Math.max(1.3, easeFactor - 0.2);
                reviewState.state = "LEARNING";
                break;

            case HARD:
                repetitions = repetitions + 1;
                int baseHard = (repetitions == 1) ? 2 : Math.max(1, (int) Math.round(interval * 1.2));
                interval = (int) Math.round(baseHard * lengthFactor);
                easeFactor = Math.max(1.3, easeFactor - 0.15);
                reviewState.state = "REVIEW";
                break;

            case GOOD:
                int baseGood;
                if (repetitions == 0) {
                    baseGood = 3;
                } else if (repetitions == 1) {
                    baseGood = 6;
                } else {
                    baseGood = (int) Math.round(interval * easeFactor);
                }
                interval = (int) Math.round(baseGood * lengthFactor);
                repetitions = repetitions + 1;
                easeFactor = Math.max(1.3, easeFactor + 0.1);
                reviewState.state = "REVIEW";
                break;

            case EASY:
                int baseEasy;
                if (repetitions == 0) {
                    baseEasy = 5;
                } else if (repetitions == 1) {
                    baseEasy = 7;
                } else {
                    baseEasy = (int) Math.round(interval * easeFactor * 1.3);
                }
                interval = (int) Math.round(baseEasy * lengthFactor);
                repetitions = repetitions + 1;
                easeFactor = Math.max(1.3, easeFactor + 0.15);
                reviewState.state = "REVIEW";
                break;
        }

        if (interval < 1) interval = 1;

        reviewState.repetitions = repetitions;
        reviewState.interval = interval;
        reviewState.easeFactor = easeFactor;
        reviewState.lastReviewedDate = nowTimestamp;
        reviewState.nextReviewDate = nowTimestamp + (interval * ONE_DAY_MS);

        return reviewState;
    }

    public static ReviewStateEntity calculateNextReview(ReviewStateEntity reviewState, int rating, long nowTimestamp) {
        return calculateNextReview(null, reviewState, rating, nowTimestamp);
    }
}
