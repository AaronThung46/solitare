package com.solitaire.model;

import java.util.List;

public class TableauPile extends Pile {
    @Override
    public boolean canAddCard(Card card) {
        if (isEmpty()) {
            return card.getRank() == Rank.KING;
        }

        Card topCard = getTopCard();
        if (!topCard.isFaceUp()) {
            return false;
        }

        boolean differentColor = topCard.getSuit().getColor() != card.getSuit().getColor();
        boolean descendingValue = topCard.getRank().getValue() == card.getRank().getValue() + 1;

        return differentColor && descendingValue;
    }

    public boolean canAddCards(List<Card> newCards) {
        if (newCards == null || newCards.isEmpty()) {
            return false;
        }
        return canAddCard(newCards.get(0));
    }
}
