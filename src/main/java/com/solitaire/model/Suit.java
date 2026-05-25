package com.solitaire.model;

public enum Suit {
    HEARTS("Hearts", Color.RED),
    DIAMONDS("Diamonds", Color.RED),
    CLUBS("Clubs", Color.BLACK),
    SPADES("Spades", Color.BLACK);

    public enum Color {
        RED, BLACK
    }

    private final String name;
    private final Color color;

    Suit(String name, Color color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }
}
