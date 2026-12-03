package com.studypulse.app.domain.spacedrepetition;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.ReviewStateEntity;

import org.junit.Before;
import org.junit.Test;

public class SM2AlgorithmTest {

    private Card card;
    private ReviewStateEntity state;
    private static final long NOW = 1700000000000L; // fixed timestamp
    private static final long ONE_MINUTE_MS = 60 * 1000L;

    @Before
    public void setUp() {
        card = new Card(1, "apple", "A fruit", "Eat an apple.");
        state = new ReviewStateEntity(1);
    }

    @Test
    public void testIsRepeatInSession() {
        assertTrue(SM2Algorithm.isRepeatInSession(SM2Algorithm.AGAIN));
        assertTrue(SM2Algorithm.isRepeatInSession(SM2Algorithm.HARD));
        assertFalse(SM2Algorithm.isRepeatInSession(SM2Algorithm.GOOD));
        assertFalse(SM2Algorithm.isRepeatInSession(SM2Algorithm.EASY));
    }

    @Test
    public void testRatingAgain_ResetsRepetitionsAndDecreasesEaseFactor() {
        state.repetitions = 3;
        state.interval = 10;
        state.easeFactor = 2.5;
        state.state = "REVIEW";

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(card, state, SM2Algorithm.AGAIN, NOW);

        assertNotNull(updated);
        assertEquals(0, updated.repetitions);
        assertEquals(1, updated.interval);
        assertEquals("RELEARNING", updated.state);
        assertEquals(2.3, updated.easeFactor, 0.001);
        assertEquals(NOW + ONE_MINUTE_MS, updated.nextReviewDate);
    }

    @Test
    public void testRatingHard_IncreasesRepetitionsAndInterval() {
        state.repetitions = 1;
        state.interval = 6;
        state.easeFactor = 2.5;
        state.state = "REVIEW";

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(card, state, SM2Algorithm.HARD, NOW);

        assertNotNull(updated);
        assertEquals(2, updated.repetitions);
        assertEquals(2, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(2.35, updated.easeFactor, 0.001);
    }

    @Test
    public void testRatingGood_FirstTime_SetsIntervalToThree() {
        state.repetitions = 0;
        state.state = "NEW";

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(card, state, SM2Algorithm.GOOD, NOW);

        assertNotNull(updated);
        assertEquals("LEARNING", updated.state);
    }

    @Test
    public void testRatingEasy_FirstTime_SetsIntervalToFour() {
        state.repetitions = 0;
        state.state = "NEW";

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(card, state, SM2Algorithm.EASY, NOW);

        assertNotNull(updated);
        assertEquals(1, updated.repetitions);
        assertEquals(4, updated.interval);
        assertEquals("REVIEW", updated.state);
    }
}
