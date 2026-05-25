package com.solitaire.model;

public class Card {
    private final Suit suit;
    private final Rank rank;
    private boolean faceUp;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
        this.faceUp = false;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public boolean isFaceUp() {
        return faceUp;
    }

    public void setFaceUp(boolean faceUp) {
        this.faceUp = faceUp;
    }

    public void flip() {
        this.faceUp = !this.faceUp;
    }

    @Override
    public String toString() {
        return rank.getDisplay() + " of " + suit.getName() + (faceUp ? " (Up)" : " (Down)");
    }
}
