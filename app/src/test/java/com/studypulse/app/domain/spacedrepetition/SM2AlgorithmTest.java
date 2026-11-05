package com.studypulse.app.domain.spacedrepetition;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.studypulse.app.data.local.entity.CardEntity;

import org.junit.Before;
import org.junit.Test;

public class SM2AlgorithmTest {

    private CardEntity card;
    private static final long NOW = 1700000000000L;
    private static final long ONE_DAY_MS = 24 * 60 * 60 * 1000L;

    @Before
    public void setUp() {
        card = new CardEntity(1, "battery", "meaning", "example");
    }

    @Test
    public void testRatingAgain_ResetsRepetitionsAndDecreasesEaseFactor() {
        card.repetitions = 3;
        card.interval = 10;
        card.easeFactor = 2.5;

        CardEntity updated = SM2Algorithm.calculateNextReview(card, SM2Algorithm.AGAIN, NOW);

        assertNotNull(updated);
        assertEquals(0, updated.repetitions);
        assertEquals(1, updated.interval);
        assertEquals("LEARNING", updated.state);
        assertEquals(2.3, updated.easeFactor, 0.001);
        assertEquals(NOW + ONE_DAY_MS, updated.nextReviewDate);
    }

    @Test
    public void testRatingHard_IncreasesRepetitionsAndInterval() {
        card.repetitions = 1;
        card.interval = 6;
        card.easeFactor = 2.5;

        CardEntity updated = SM2Algorithm.calculateNextReview(card, SM2Algorithm.HARD, NOW);

        assertNotNull(updated);
        assertEquals(2, updated.repetitions);
        assertEquals(7, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(2.35, updated.easeFactor, 0.001);
        assertEquals(NOW + (7 * ONE_DAY_MS), updated.nextReviewDate);
    }

    @Test
    public void testRatingGood_FirstTime_SetsIntervalToOne() {
        card.repetitions = 0;

        CardEntity updated = SM2Algorithm.calculateNextReview(card, SM2Algorithm.GOOD, NOW);

        assertNotNull(updated);
        assertEquals(1, updated.repetitions);
        assertEquals(1, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(2.6, updated.easeFactor, 0.001);
        assertEquals(NOW + ONE_DAY_MS, updated.nextReviewDate);
    }

    @Test
    public void testRatingGood_SecondTime_SetsIntervalToSix() {
        card.repetitions = 1;
        card.interval = 1;

        CardEntity updated = SM2Algorithm.calculateNextReview(card, SM2Algorithm.GOOD, NOW);

        assertNotNull(updated);
        assertEquals(2, updated.repetitions);
        assertEquals(6, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(NOW + (6 * ONE_DAY_MS), updated.nextReviewDate);
    }

    @Test
    public void testRatingEasy_FirstTime_SetsIntervalToFour() {
        card.repetitions = 0;

        CardEntity updated = SM2Algorithm.calculateNextReview(card, SM2Algorithm.EASY, NOW);

        assertNotNull(updated);
        assertEquals(1, updated.repetitions);
        assertEquals(4, updated.interval);
        assertEquals("REVIEW", updated.state);
        assertEquals(2.65, updated.easeFactor, 0.001);
        assertEquals(NOW + (4 * ONE_DAY_MS), updated.nextReviewDate);
    }
}
