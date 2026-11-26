package com.studypulse.app.data.model;

import com.studypulse.app.data.local.entity.Card;
import com.studypulse.app.data.local.entity.ReviewStateEntity;

public class CardItem {
    public Card card;
    public ReviewStateEntity reviewState;

    public CardItem(Card card, ReviewStateEntity reviewState) {
        this.card = card;
        this.reviewState = reviewState;
    }
}
