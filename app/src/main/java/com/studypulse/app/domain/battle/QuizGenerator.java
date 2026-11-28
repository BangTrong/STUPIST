package com.studypulse.app.domain.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Builds quiz questions from cards: the prompt is the card front, the right option is the card
 * back, and the wrong options are backs of other cards (no duplicates).
 */
public class QuizGenerator {

    public static final int OPTION_COUNT = 4;
    public static final int MAX_QUESTIONS = 10;

    private final Random random;

    public QuizGenerator() {
        this(new Random());
    }

    public QuizGenerator(Random random) {
        this.random = random;
    }

    /** Practice needs at least OPTION_COUNT cards with different answers. */
    public boolean hasEnoughCards(List<QuizCard> cards) {
        return countDistinctBacks(cards) >= OPTION_COUNT;
    }

    public List<QuizQuestion> generate(List<QuizCard> cards) {
        List<QuizQuestion> result = new ArrayList<>();
        if (!hasEnoughCards(cards)) {
            return result;
        }

        List<QuizCard> shuffled = new ArrayList<>(cards);
        Collections.shuffle(shuffled, random);
        int total = Math.min(MAX_QUESTIONS, shuffled.size());

        for (int i = 0; i < total; i++) {
            QuizCard card = shuffled.get(i);
            result.add(buildQuestion(card, cards));
        }
        return result;
    }

    private QuizQuestion buildQuestion(QuizCard card, List<QuizCard> allCards) {
        List<String> wrongPool = new ArrayList<>();
        for (QuizCard other : allCards) {
            String back = other.getBack();
            if (!back.equals(card.getBack()) && !wrongPool.contains(back)) {
                wrongPool.add(back);
            }
        }
        Collections.shuffle(wrongPool, random);

        List<String> options = new ArrayList<>(wrongPool.subList(0, OPTION_COUNT - 1));
        options.add(card.getBack());
        Collections.shuffle(options, random);

        return new QuizQuestion(card.getFront(), options, options.indexOf(card.getBack()));
    }

    private int countDistinctBacks(List<QuizCard> cards) {
        List<String> seen = new ArrayList<>();
        for (QuizCard card : cards) {
            if (!seen.contains(card.getBack())) {
                seen.add(card.getBack());
            }
        }
        return seen.size();
    }
}
