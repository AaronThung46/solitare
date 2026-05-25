package com.solitaire.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameModel {
    private final StockPile stockPile;
    private final WastePile wastePile;
    private final List<FoundationPile> foundationPiles;
    private final List<TableauPile> tableauPiles;
    private List<Card> initialStockCards;
    private List<List<Card>> initialTableauCards;

    public GameModel() {
        stockPile = new StockPile();
        wastePile = new WastePile();
        foundationPiles = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            foundationPiles.add(new FoundationPile(suit));
        }
        tableauPiles = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            tableauPiles.add(new TableauPile());
        }
        startNewGame();
    }

    public void startNewGame() {
        stockPile.clear();
        wastePile.clear();
        for (FoundationPile fp : foundationPiles) fp.clear();
        for (TableauPile tp : tableauPiles) tp.clear();

        Deck deck = new Deck();
        deck.shuffle();

        // Deal to Tableau
        initialTableauCards = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            initialTableauCards.add(new ArrayList<>());
        }
        for (int i = 0; i < 7; i++) {
            for (int j = i; j < 7; j++) {
                Card card = deck.draw();
                if (i == j) {
                    card.setFaceUp(true);
                } else {
                    card.setFaceUp(false);
                }
                tableauPiles.get(j).addCard(card);
                initialTableauCards.get(j).add(card);
            }
        }

        // Remaining to Stock
        initialStockCards = new ArrayList<>();
        while (true) {
            Card card = deck.draw();
            if (card == null) break;
            card.setFaceUp(false);
            stockPile.addCard(card);
            initialStockCards.add(card);
        }
    }

    public void resetGame() {
        stockPile.clear();
        wastePile.clear();
        for (FoundationPile fp : foundationPiles) fp.clear();
        for (TableauPile tp : tableauPiles) tp.clear();

        // Restore Tableau
        for (int i = 0; i < 7; i++) {
            List<Card> initialCards = initialTableauCards.get(i);
            for (int j = 0; j < initialCards.size(); j++) {
                Card card = initialCards.get(j);
                // In Solitaire, the i-th card of the i-th pile is face up
                // Wait, my dealing logic was: for j from i to 7, deal card to pile j.
                // So pile j gets a card when i <= j.
                // The card dealt to pile j when i == j is face up.
                // So the LAST card added to pile j during the deal is face up.
                card.setFaceUp(j == initialCards.size() - 1);
                tableauPiles.get(i).addCard(card);
            }
        }

        // Restore Stock
        for (Card card : initialStockCards) {
            card.setFaceUp(false);
            stockPile.addCard(card);
        }
    }

    public void drawFromStock() {
        if (stockPile.isEmpty()) {
            recycleWaste();
        } else {
            Card card = stockPile.removeTopCard();
            card.setFaceUp(true);
            wastePile.addCard(card);
        }
    }

    private void recycleWaste() {
        while (!wastePile.isEmpty()) {
            Card card = wastePile.removeTopCard();
            card.setFaceUp(false);
            stockPile.addCard(card);
        }
    }

    public boolean moveFromWasteToTableau(int tableauIndex) {
        if (wastePile.isEmpty()) return false;
        Card card = wastePile.getTopCard();
        TableauPile tp = tableauPiles.get(tableauIndex);
        if (tp.canAddCard(card)) {
            tp.addCard(wastePile.removeTopCard());
            return true;
        }
        return false;
    }

    public boolean moveFromWasteToFoundation(int foundationIndex) {
        if (wastePile.isEmpty()) return false;
        Card card = wastePile.getTopCard();
        FoundationPile fp = foundationPiles.get(foundationIndex);
        if (fp.canAddCard(card)) {
            fp.addCard(wastePile.removeTopCard());
            return true;
        }
        return false;
    }

    public boolean moveTableauToTableau(int fromIndex, int cardCount, int toIndex) {
        TableauPile fromTp = tableauPiles.get(fromIndex);
        TableauPile toTp = tableauPiles.get(toIndex);
        
        List<Card> cardsToMove = fromTp.getCards().subList(fromTp.size() - cardCount, fromTp.size());
        if (toTp.canAddCards(cardsToMove)) {
            List<Card> removed = fromTp.removeCards(cardCount);
            toTp.addCards(removed);
            autoFlipTableau(fromIndex);
            return true;
        }
        return false;
    }

    public boolean moveTableauToFoundation(int tableauIndex, int foundationIndex) {
        TableauPile tp = tableauPiles.get(tableauIndex);
        if (tp.isEmpty()) return false;
        
        Card card = tp.getTopCard();
        FoundationPile fp = foundationPiles.get(foundationIndex);
        
        if (fp.canAddCard(card)) {
            fp.addCard(tp.removeTopCard());
            autoFlipTableau(tableauIndex);
            return true;
        }
        return false;
    }

    private void autoFlipTableau(int tableauIndex) {
        TableauPile tp = tableauPiles.get(tableauIndex);
        if (!tp.isEmpty() && !tp.getTopCard().isFaceUp()) {
            tp.getTopCard().setFaceUp(true);
        }
    }

    public StockPile getStockPile() {
        return stockPile;
    }

    public WastePile getWastePile() {
        return wastePile;
    }

    public List<FoundationPile> getFoundationPiles() {
        return foundationPiles;
    }

    public List<TableauPile> getTableauPiles() {
        return tableauPiles;
    }

    public boolean isGameOver() {
        for (FoundationPile fp : foundationPiles) {
            if (fp.size() != 13) return false;
        }
        return true;
    }
}
