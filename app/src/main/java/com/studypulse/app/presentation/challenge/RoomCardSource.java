package com.studypulse.app.presentation.challenge;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.studypulse.app.data.local.entity.Deck;
import com.studypulse.app.data.local.AppDatabase;
import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.domain.battle.CardSource;
import com.studypulse.app.domain.battle.QuizCard;

import java.util.ArrayList;
import java.util.List;

/**
 * Đọc card của một deck từ Room của nhóm (chỉ đọc, không ghi review state).
 * Phải gọi trên luồng nền.
 */
public class RoomCardSource implements CardSource {

    private final AppDatabase database;

    public RoomCardSource(AppDatabase database) {
        this.database = database;
    }

    @Override
    public List<QuizCard> loadCards(long deckId) {
        List<QuizCard> result = new ArrayList<>();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            return result;
        }

        boolean ownsDeck = false;

        for (Deck deck : database.deckDao().getAllDecksByUserId(user.getUid())) {
            if (deck.getId() == deckId) {
                ownsDeck = true;
                break;
            }
        }

        if (!ownsDeck) {
            return result;
        }
        for (Card card : database.cardDao().getCardsByDeckId((int) deckId)) {
            if (isUsable(card)) {
                result.add(new QuizCard(card.getFront().trim(), card.getBack().trim()));
            }
        }
        return result;
    }

    private boolean isUsable(Card card) {
        return card.getFront() != null && !card.getFront().trim().isEmpty()
                && card.getBack() != null && !card.getBack().trim().isEmpty();
    }
}