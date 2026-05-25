package com.solitaire.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Pile {
    protected final List<Card> cards = new ArrayList<>();

    public void addCard(Card card) {
        cards.add(card);
    }

    public void addCards(List<Card> newCards) {
        cards.addAll(newCards);
    }

    public Card removeTopCard() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.remove(cards.size() - 1);
    }

    public List<Card> removeCards(int count) {
        List<Card> removed = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            removed.add(0, removeTopCard());
        }
        return removed;
    }

    public Card getTopCard() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.get(cards.size() - 1);
    }

    public List<Card> getCards() {
        return cards;
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public abstract boolean canAddCard(Card card);

    public void clear() {
        cards.clear();
    }
}
