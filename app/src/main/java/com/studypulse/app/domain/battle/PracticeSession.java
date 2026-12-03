package com.studypulse.app.domain.battle;

import java.util.List;

/**
 * State and scoring of one Practice run (graded on the device).
 * Score per question: 100 for a right answer + up to 50 time bonus. Wrong or timed out = 0.
 */
public class PracticeSession {

    public static final int SECONDS_PER_QUESTION = 15;
    public static final int POINTS_CORRECT = 100;
    public static final int MAX_TIME_BONUS = 50;

    private final List<QuizQuestion> questions;
    private int currentIndex = 0;
    private int correctCount = 0;
    private int score = 0;

    public PracticeSession(List<QuizQuestion> questions) {
        this.questions = questions;
    }

    public boolean isFinished() {
        return currentIndex >= questions.size();
    }

    public QuizQuestion getCurrentQuestion() {
        return questions.get(currentIndex);
    }

    public int getCurrentNumber() {
        return Math.min(currentIndex + 1, questions.size());
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getScore() {
        return score;
    }

    /**
     * Records the answer for the current question and moves to the next one.
     *
     * @param chosenIndex      selected option index, or -1 if time ran out
     * @param secondsRemaining seconds left on the timer when answered
     * @return true if the answer was right
     */
    public boolean answer(int chosenIndex, int secondsRemaining) {
        boolean right = chosenIndex == getCurrentQuestion().getCorrectIndex();
        if (right) {
            correctCount++;
            int remaining = Math.max(0, Math.min(secondsRemaining, SECONDS_PER_QUESTION));
            score += POINTS_CORRECT + MAX_TIME_BONUS * remaining / SECONDS_PER_QUESTION;
        }
        currentIndex++;
        return right;
    }
}
