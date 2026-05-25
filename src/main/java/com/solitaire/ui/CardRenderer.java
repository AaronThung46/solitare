package com.solitaire.ui;

import com.solitaire.model.Card;
import com.solitaire.model.Suit;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CardRenderer {
    public static final int CARD_WIDTH = 70;
    public static final int CARD_HEIGHT = 100;
    public static final int CORNER_RADIUS = 10;

    public void drawCard(Graphics2D g2, Card card, int x, int y) {
        // Shadow
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillRoundRect(x + 2, y + 2, CARD_WIDTH, CARD_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);

        if (card.isFaceUp()) {
            drawFaceUp(g2, card, x, y);
        } else {
            drawFaceDown(g2, x, y);
        }
    }

    private void drawFaceUp(Graphics2D g2, Card card, int x, int y) {
        // Card Background
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);

        // Rank and Suit Color
        Color contentColor = card.getSuit().getColor() == Suit.Color.RED ? Color.RED : Color.BLACK;
        g2.setColor(contentColor);

        Font font = new Font("Arial", Font.BOLD, 18);
        g2.setFont(font);
        
        String rankStr = card.getRank().getDisplay();
        g2.drawString(rankStr, x + 5, y + 20);

        // Draw Suit Symbol
        drawSuitSymbol(g2, card.getSuit(), x + 5, y + 25, 15);
        
        // Large Center Suit
        drawSuitSymbol(g2, card.getSuit(), x + (CARD_WIDTH / 2) - 15, y + (CARD_HEIGHT / 2) - 15, 30);
    }

    private void drawFaceDown(Graphics2D g2, int x, int y) {
        // Card Background
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);
        
        // Pattern
        g2.setColor(new Color(30, 80, 150));
        int margin = 5;
        g2.fillRoundRect(x + margin, y + margin, CARD_WIDTH - (margin * 2), CARD_HEIGHT - (margin * 2), CORNER_RADIUS - 2, CORNER_RADIUS - 2);
        
        g2.setColor(new Color(255, 255, 255, 50));
        for (int i = 0; i < 5; i++) {
            g2.drawLine(x + margin + (i * 12), y + margin, x + margin + (i * 12) + 10, y + CARD_HEIGHT - margin);
        }

        g2.setColor(Color.LIGHT_GRAY);
        g2.drawRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);
    }

    private void drawSuitSymbol(Graphics2D g2, Suit suit, int x, int y, int size) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        switch (suit) {
            case HEARTS:
                drawHeart(g2, x, y, size);
                break;
            case DIAMONDS:
                drawDiamond(g2, x, y, size);
                break;
            case CLUBS:
                drawClub(g2, x, y, size);
                break;
            case SPADES:
                drawSpade(g2, x, y, size);
                break;
        }
    }

    private void drawHeart(Graphics2D g2, int x, int y, int size) {
        int[] xp = {x + size / 2, x + size, x + size, x + size / 2, x, x};
        int[] yp = {y + size / 4, y, y + size / 2, y + size, y + size / 2, y};
        g2.fillOval(x, y, size / 2 + 1, size / 2 + 1);
        g2.fillOval(x + size / 2, y, size / 2 + 1, size / 2 + 1);
        int[] tx = {x, x + size, x + size / 2};
        int[] ty = {y + size / 3, y + size / 3, y + size};
        g2.fillPolygon(tx, ty, 3);
    }

    private void drawDiamond(Graphics2D g2, int x, int y, int size) {
        int[] xp = {x + size / 2, x + size, x + size / 2, x};
        int[] yp = {y, y + size / 2, y + size, y + size / 2};
        g2.fillPolygon(xp, yp, 4);
    }

    private void drawClub(Graphics2D g2, int x, int y, int size) {
        int r = size / 2;
        g2.fillOval(x + size / 4, y, r, r);
        g2.fillOval(x, y + size / 3, r, r);
        g2.fillOval(x + size / 2, y + size / 3, r, r);
        g2.fillRect(x + size / 2 - 2, y + size / 2, 4, size / 2);
    }

    private void drawSpade(Graphics2D g2, int x, int y, int size) {
        int[] tx = {x, x + size, x + size / 2};
        int[] ty = {y + size / 2, y + size / 2, y};
        g2.fillPolygon(tx, ty, 3);
        g2.fillOval(x, y + size / 3, size / 2 + 1, size / 2 + 1);
        g2.fillOval(x + size / 2, y + size / 3, size / 2 + 1, size / 2 + 1);
        g2.fillRect(x + size / 2 - 2, y + size / 2, 4, size / 2);
    }

    public void drawEmptyPile(Graphics2D g2, int x, int y) {
        g2.setColor(new Color(0, 0, 0, 30));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5}, 0));
        g2.drawRoundRect(x, y, CARD_WIDTH, CARD_HEIGHT, CORNER_RADIUS, CORNER_RADIUS);
        g2.setStroke(new BasicStroke(1));
    }
}
