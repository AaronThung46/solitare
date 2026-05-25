package com.solitaire.model;

public class FoundationPile extends Pile {
    private final Suit suit;

    public FoundationPile(Suit suit) {
        this.suit = suit;
    }

    public Suit getSuit() {
        return suit;
    }

    @Override
    public boolean canAddCard(Card card) {
        if (card.getSuit() != suit) {
            return false;
        }

        if (isEmpty()) {
            return card.getRank() == Rank.ACE;
        }

        Card topCard = getTopCard();
        return card.getRank().getValue() == topCard.getRank().getValue() + 1;
    }
}
