package com.studypulse.app.domain.battle;

import java.util.List;

/** One multiple-choice question: a prompt, the options and the index of the right option. */
public class QuizQuestion {
    private final String prompt;
    private final List<String> options;
    private final int correctIndex;

    public QuizQuestion(String prompt, List<String> options, int correctIndex) {
        this.prompt = prompt;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public String getPrompt() {
        return prompt;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }
}
