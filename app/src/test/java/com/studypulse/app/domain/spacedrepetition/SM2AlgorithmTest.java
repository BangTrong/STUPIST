package com.studypulse.app.domain.spacedrepetition;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.studypulse.app.data.local.entity.ReviewStateEntity;

import org.junit.Before;
import org.junit.Test;

public class SM2AlgorithmTest {

    private ReviewStateEntity state;
    private static final long NOW = 1700000000000L; // fixed timestamp
    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000L;

    @Before
    public void setUp() {
        state = new ReviewStateEntity(1);
    }

    @Test
    public void testRatingAgain_ResetsRepetitionsAndDecreasesEaseFactor() {
        state.repetitions = 3;
        state.interval = 10;
        state.easeFactor = 2.5;

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(state, SM2Algorithm.AGAIN, NOW);

        assertNotNull(updated);
        assertEquals(0, updated.repetitions);
        assertEquals(1, updated.interval);
        assertEquals("LEARNING", updated.state);
        assertEquals(2.3, updated.easeFactor, 0.001);
        assertEquals(NOW + ONE_DAY_MS, updated.nextReviewDate);
    }

    @Test
    public void testRatingHard_IncreasesRepetitionsAndInterval() {
        state.repetitions = 1;
        state.interval = 6;
        state.easeFactor = 2.5;

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(state, SM2Algorithm.HARD, NOW);

        assertNotNull(updated);
        assertEquals(2, updated.repetitions);
        assertEquals(7, updated.interval); // 6 * 1.2 = 7.2 -> round to 7
        assertEquals("REVIEW", updated.state);
        assertEquals(2.35, updated.easeFactor, 0.001);
        assertEquals(NOW + (7 * ONE_DAY_MS), updated.nextReviewDate);
    }

    @Test
    public void testRatingGood_FirstTime_SetsIntervalToOne() {
        state.repetitions = 0;

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(state, SM2Algorithm.GOOD, NOW);

        assertNotNull(updated);
        assertEquals(1, updated.repetitions);
        assertEquals(1, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(2.6, updated.easeFactor, 0.001);
        assertEquals(NOW + ONE_DAY_MS, updated.nextReviewDate);
    }

    @Test
    public void testRatingGood_SecondTime_SetsIntervalToSix() {
        state.repetitions = 1;
        state.interval = 1;

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(state, SM2Algorithm.GOOD, NOW);

        assertNotNull(updated);
        assertEquals(2, updated.repetitions);
        assertEquals(6, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(NOW + (6 * ONE_DAY_MS), updated.nextReviewDate);
    }

    @Test
    public void testRatingEasy_FirstTime_SetsIntervalToFour() {
        state.repetitions = 0;

        ReviewStateEntity updated = SM2Algorithm.calculateNextReview(state, SM2Algorithm.EASY, NOW);

        assertNotNull(updated);
        assertEquals(1, updated.repetitions);
        assertEquals(4, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(2.65, updated.easeFactor, 0.001);
        assertEquals(NOW + (4 * ONE_DAY_MS), updated.nextReviewDate);
    }
}
