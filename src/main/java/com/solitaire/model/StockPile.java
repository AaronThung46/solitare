package com.solitaire.model;

public class StockPile extends Pile {
    @Override
    public boolean canAddCard(Card card) {
        return false; // Cards are only added during initialization or from recycling waste
    }
}
