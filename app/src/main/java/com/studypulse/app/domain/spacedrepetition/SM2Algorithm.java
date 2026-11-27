package com.studypulse.app.domain.spacedrepetition;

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
     * Calculates updated card review state and next review interval according to SM-2 algorithm.
     * @param reviewState the review state entity for the card
     * @param rating rating given by user (1=Again, 2=Hard, 3=Good, 4=Easy)
     * @param nowTimestamp current timestamp in millis
     * @return updated ReviewStateEntity
     */
    public static ReviewStateEntity calculateNextReview(ReviewStateEntity reviewState, int rating, long nowTimestamp) {
        if (reviewState == null) return null;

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
                interval = Math.max(1, (int) Math.round(interval * 1.2));
                easeFactor = Math.max(1.3, easeFactor - 0.15);
                reviewState.state = "REVIEW";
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
                reviewState.state = "REVIEW";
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
                reviewState.state = "REVIEW";
                break;
        }

        reviewState.repetitions = repetitions;
        reviewState.interval = interval;
        reviewState.easeFactor = easeFactor;
        reviewState.lastReviewedDate = nowTimestamp;
        reviewState.nextReviewDate = nowTimestamp + (interval * ONE_DAY_MS);

        return reviewState;
    }
}
