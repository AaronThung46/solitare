package com.solitaire.model;

public class WastePile extends Pile {
    @Override
    public boolean canAddCard(Card card) {
        return true; // Waste receives cards from Stock
    }
}
