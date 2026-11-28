package com.studypulse.app.domain.battle;

import java.util.ArrayList;
import java.util.List;

/** SAMPLE DATA so Practice can run before the Room hookup. Replace with RepositoryCardSource. */
public class SampleCardSource implements CardSource {

    @Override
    public List<QuizCard> loadCards(long deckId) {
        String[][] words = {
                {"apple", "quả táo"}, {"orange", "quả cam"}, {"banana", "quả chuối"},
                {"grape", "quả nho"}, {"mango", "quả xoài"}, {"lemon", "quả chanh"},
                {"peach", "quả đào"}, {"melon", "quả dưa"}, {"cherry", "quả anh đào"},
                {"pear", "quả lê"}, {"plum", "quả mận"}, {"coconut", "quả dừa"}
        };
        List<QuizCard> cards = new ArrayList<>();
        for (String[] w : words) {
            cards.add(new QuizCard(w[0], w[1]));
        }
        return cards;
    }
}
