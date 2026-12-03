package com.studypulse.app.domain.spacedrepetition;

import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.ReviewStateEntity;

public class SM2Algorithm {
    public static final int AGAIN = 1;
    public static final int HARD = 2;
    public static final int GOOD = 3;
    public static final int EASY = 4;

    private static final long ONE_MINUTE_MS = 60 * 1000L;
    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000L;
    public static final long SESSION_REQUEUE_WINDOW_MS = 15 * ONE_MINUTE_MS;

    // Các bước học ngắn tính bằng phút (giống <1m -> <10m)
    private static final int AGAIN_STEP_MIN = 1;
    private static final int HARD_FIRST_STEP_MIN = 6;
    private static final int GOOD_SECOND_STEP_MIN = 10;

    private static class ScheduleResult {
        final int repetitions;
        final int interval;
        final double easeFactor;
        final String state;
        final long delayMillis;
        final String label;

        ScheduleResult(int repetitions, int interval, double easeFactor,
                       String state, long delayMillis, String label) {
            this.repetitions = repetitions;
            this.interval = interval;
            this.easeFactor = easeFactor;
            this.state = state;
            this.delayMillis = delayMillis;
            this.label = label;
        }
    }

    public static boolean isRepeatInSession(int rating) {
        return rating == AGAIN || rating == HARD;
    }

    public static boolean isRepeatInSession(ReviewStateEntity updatedState, int rating, long nowTimestamp) {
        if (updatedState != null && updatedState.nextReviewDate > 0) {
            return updatedState.nextReviewDate <= nowTimestamp + SESSION_REQUEUE_WINDOW_MS;
        }
        return isRepeatInSession(rating);
    }

    public static double getLengthFactor(Card card) {
        if (card == null || card.getFront() == null) return 1.0;
        int length = card.getFront().trim().length();
        if (length <= 5) return 1.0;
        if (length <= 10) return 1.2;
        if (length <= 15) return 1.5;
        return 1.8;
    }

    public static String getIntervalText(Card card, ReviewStateEntity reviewState, int rating) {
        return evaluate(card, reviewState, rating).label;
    }

    public static String getIntervalText(ReviewStateEntity reviewState, int rating) {
        return getIntervalText(null, reviewState, rating);
    }

    public static ReviewStateEntity calculateNextReview(Card card, ReviewStateEntity reviewState, int rating, long nowTimestamp) {
        if (reviewState == null) return null;

        ScheduleResult res = evaluate(card, reviewState, rating);
        reviewState.repetitions = res.repetitions;
        reviewState.interval = res.interval;
        reviewState.easeFactor = res.easeFactor;
        reviewState.state = res.state;
        reviewState.lastReviewedDate = nowTimestamp;
        reviewState.nextReviewDate = nowTimestamp + res.delayMillis;

        return reviewState;
    }

    public static ReviewStateEntity calculateNextReview(ReviewStateEntity reviewState, int rating, long nowTimestamp) {
        return calculateNextReview(null, reviewState, rating, nowTimestamp);
    }

    private static ScheduleResult evaluate(Card card, ReviewStateEntity state, int rating) {
        int reps = (state != null) ? Math.max(0, state.repetitions) : 0;
        int currentInterval = (state != null) ? Math.max(1, state.interval) : 1;
        double ease = (state != null && state.easeFactor > 0) ? Math.max(1.3, state.easeFactor) : 2.5;
        String currentState = (state != null && state.state != null) ? state.state : "NEW";
        double lengthFactor = getLengthFactor(card);

        boolean inShortStep = reps == 0 || "LEARNING".equals(currentState) || "RELEARNING".equals(currentState);

        if (inShortStep) {
            boolean alreadyAtTenMinStep = "LEARNING".equals(currentState) && currentInterval >= GOOD_SECOND_STEP_MIN;

            switch (rating) {
                case AGAIN: {
                    double nextEase = Math.max(1.3, ease - 0.2);
                    long delayMs = AGAIN_STEP_MIN * ONE_MINUTE_MS;
                    return new ScheduleResult(0, AGAIN_STEP_MIN, nextEase, "LEARNING", delayMs, formatMinutes(AGAIN_STEP_MIN));
                }
                case HARD: {
                    double nextEase = Math.max(1.3, ease - 0.15);
                    int hardMin = alreadyAtTenMinStep ? GOOD_SECOND_STEP_MIN : HARD_FIRST_STEP_MIN;
                    long delayMs = hardMin * ONE_MINUTE_MS;
                    return new ScheduleResult(0, hardMin, nextEase, "LEARNING", delayMs, formatMinutes(hardMin));
                }
                case GOOD: {
                    if (!alreadyAtTenMinStep) {
                        // Bước 1 -> chuyển sang bước <10m, thẻ xuất hiện lại sẽ đổi mốc nút
                        long delayMs = GOOD_SECOND_STEP_MIN * ONE_MINUTE_MS;
                        return new ScheduleResult(0, GOOD_SECOND_STEP_MIN, ease, "LEARNING", delayMs, formatMinutes(GOOD_SECOND_STEP_MIN));
                    } else {
                        // Đã qua <10m -> tốt nghiệp sang ngày
                        int days = Math.max(1, (int) Math.round(1 * lengthFactor));
                        long delayMs = days * ONE_DAY_MS;
                        return new ScheduleResult(1, days, ease, "REVIEW", delayMs, formatDays(days));
                    }
                }
                case EASY:
                default: {
                    double nextEase = Math.max(1.3, ease + 0.15);
                    int days = Math.max(1, (int) Math.round(4 * lengthFactor));
                    long delayMs = days * ONE_DAY_MS;
                    return new ScheduleResult(1, days, nextEase, "REVIEW", delayMs, formatDays(days));
                }
            }
        }

        // Thẻ đã tốt nghiệp (REVIEW)
        switch (rating) {
            case AGAIN: {
                double nextEase = Math.max(1.3, ease - 0.2);
                long delayMs = AGAIN_STEP_MIN * ONE_MINUTE_MS;
                return new ScheduleResult(0, AGAIN_STEP_MIN, nextEase, "RELEARNING", delayMs, formatMinutes(AGAIN_STEP_MIN));
            }
            case HARD: {
                double nextEase = Math.max(1.3, ease - 0.15);
                int baseHard = (reps == 1) ? 2 : Math.max(1, (int) Math.round(currentInterval * 1.2));
                int days = Math.max(1, (int) Math.round(baseHard * lengthFactor));
                long delayMs = days * ONE_DAY_MS;
                return new ScheduleResult(reps + 1, days, nextEase, "REVIEW", delayMs, formatDays(days));
            }
            case GOOD: {
                int baseGood;
                if (reps == 1) {
                    baseGood = 3;
                } else if (reps == 2) {
                    baseGood = 6;
                } else {
                    baseGood = Math.max(currentInterval + 1, (int) Math.round(currentInterval * ease));
                }
                int days = Math.max(1, (int) Math.round(baseGood * lengthFactor));
                long delayMs = days * ONE_DAY_MS;
                return new ScheduleResult(reps + 1, days, ease, "REVIEW", delayMs, formatDays(days));
            }
            case EASY:
            default: {
                double nextEase = Math.max(1.3, ease + 0.15);
                int baseEasy;
                if (reps == 1) {
                    baseEasy = 5;
                } else if (reps == 2) {
                    baseEasy = 7;
                } else {
                    baseEasy = Math.max(currentInterval + 2, (int) Math.round(currentInterval * ease * 1.3));
                }
                int days = Math.max(1, (int) Math.round(baseEasy * lengthFactor));
                long delayMs = days * ONE_DAY_MS;
                return new ScheduleResult(reps + 1, days, nextEase, "REVIEW", delayMs, formatDays(days));
            }
        }
    }

    private static String formatMinutes(int minutes) {
        if (minutes < 60) return "<" + minutes + "m";
        int hours = Math.max(1, Math.round(minutes / 60.0f));
        return hours + "h";
    }

    private static String formatDays(int days) {
        if (days < 30) return days + "d";
        int months = Math.max(1, Math.round(days / 30.0f));
        return months + "mo";
    }
}