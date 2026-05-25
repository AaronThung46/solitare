package com.solitaire.ui;

import com.solitaire.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel {
    private final GameModel gameModel;
    private final CardRenderer cardRenderer;

    private static final int MARGIN_X = 20;
    private static final int MARGIN_Y = 20;
    private static final int SPACING_X = 15;
    private static final int TABLEAU_OFFSET_Y = 25;

    // Dragging state
    private List<Card> draggedCards = new ArrayList<>();
    private Pile sourcePile = null;
    private Point dragOffset = new Point();
    private Point dragPosition = new Point();

    public GamePanel(GameModel gameModel) {
        this.gameModel = gameModel;
        this.cardRenderer = new CardRenderer();
        setBackground(new Color(0, 100, 0)); // Green felt
        setPreferredSize(new Dimension(800, 600));

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMousePressed(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                handleMouseReleased(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseDragged(e);
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    private void handleMousePressed(MouseEvent e) {
        Point p = e.getPoint();

        // Stock Pile
        if (getStockBounds().contains(p)) {
            gameModel.drawFromStock();
            repaint();
            return;
        }

        // Waste Pile
        if (getWasteBounds().contains(p)) {
            if (!gameModel.getWastePile().isEmpty()) {
                startDragging(gameModel.getWastePile(), gameModel.getWastePile().size() - 1, p, getWasteBounds().getLocation());
            }
            return;
        }

        // Tableau Piles
        for (int i = 0; i < 7; i++) {
            TableauPile tp = gameModel.getTableauPiles().get(i);
            Rectangle bounds = getTableauBounds(i);
            if (bounds.contains(p)) {
                // Find which card was clicked
                int cardIndex = -1;
                for (int j = tp.size() - 1; j >= 0; j--) {
                    Rectangle cardBounds = new Rectangle(bounds.x, bounds.y + (j * TABLEAU_OFFSET_Y), CardRenderer.CARD_WIDTH, CardRenderer.CARD_HEIGHT);
                    if (cardBounds.contains(p)) {
                        if (tp.getCards().get(j).isFaceUp()) {
                            cardIndex = j;
                        }
                        break;
                    }
                }
                if (cardIndex != -1) {
                    startDragging(tp, cardIndex, p, new Point(bounds.x, bounds.y + (cardIndex * TABLEAU_OFFSET_Y)));
                }
                return;
            }
        }

        // Foundation Piles
        for (int i = 0; i < 4; i++) {
            Rectangle bounds = getFoundationBounds(i);
            if (bounds.contains(p)) {
                FoundationPile fp = gameModel.getFoundationPiles().get(i);
                if (!fp.isEmpty()) {
                    startDragging(fp, fp.size() - 1, p, bounds.getLocation());
                }
                return;
            }
        }
    }

    private void startDragging(Pile pile, int cardIndex, Point mousePoint, Point cardOrigin) {
        sourcePile = pile;
        draggedCards = new ArrayList<>(pile.getCards().subList(cardIndex, pile.size()));
        dragOffset = new Point(mousePoint.x - cardOrigin.x, mousePoint.y - cardOrigin.y);
        dragPosition = mousePoint;
        repaint();
    }

    private void handleMouseDragged(MouseEvent e) {
        if (sourcePile != null) {
            dragPosition = e.getPoint();
            repaint();
        }
    }

    private void handleMouseReleased(MouseEvent e) {
        if (sourcePile == null) return;

        Point p = e.getPoint();
        boolean moved = false;

        // Try to drop on Foundation
        for (int i = 0; i < 4; i++) {
            if (getFoundationBounds(i).contains(p) && draggedCards.size() == 1) {
                if (sourcePile instanceof WastePile) {
                    moved = gameModel.moveFromWasteToFoundation(i);
                } else if (sourcePile instanceof TableauPile) {
                    int tableauIndex = gameModel.getTableauPiles().indexOf(sourcePile);
                    moved = gameModel.moveTableauToFoundation(tableauIndex, i);
                }
                if (moved) break;
            }
        }

        // Try to drop on Tableau
        if (!moved) {
            for (int i = 0; i < 7; i++) {
                if (getTableauBounds(i).contains(p)) {
                    if (sourcePile instanceof WastePile) {
                        moved = gameModel.moveFromWasteToTableau(i);
                    } else if (sourcePile instanceof TableauPile) {
                        int fromIndex = gameModel.getTableauPiles().indexOf(sourcePile);
                        moved = gameModel.moveTableauToTableau(fromIndex, draggedCards.size(), i);
                    } else if (sourcePile instanceof FoundationPile) {
                        // Solitaire rules usually don't allow moving FROM foundation back to tableau, 
                        // but some variations do. We'll skip it for simplicity or implement it if desired.
                    }
                    if (moved) break;
                }
            }
        }

        sourcePile = null;
        draggedCards.clear();
        repaint();

        if (gameModel.isGameOver()) {
            JOptionPane.showMessageDialog(this, "Congratulations! You won!");
            gameModel.startNewGame();
            repaint();
        }
    }

    private Rectangle getStockBounds() {
        return new Rectangle(MARGIN_X, MARGIN_Y, CardRenderer.CARD_WIDTH, CardRenderer.CARD_HEIGHT);
    }

    private Rectangle getWasteBounds() {
        return new Rectangle(MARGIN_X + CardRenderer.CARD_WIDTH + SPACING_X, MARGIN_Y, CardRenderer.CARD_WIDTH, CardRenderer.CARD_HEIGHT);
    }

    private Rectangle getFoundationBounds(int index) {
        int x = getWidth() - (4 * (CardRenderer.CARD_WIDTH + SPACING_X)) - MARGIN_X;
        x += index * (CardRenderer.CARD_WIDTH + SPACING_X);
        return new Rectangle(x, MARGIN_Y, CardRenderer.CARD_WIDTH, CardRenderer.CARD_HEIGHT);
    }

    private Rectangle getTableauBounds(int index) {
        int x = MARGIN_X + index * (CardRenderer.CARD_WIDTH + SPACING_X);
        int y = MARGIN_Y + CardRenderer.CARD_HEIGHT + MARGIN_Y;
        // Tableau bounds are dynamic, but for hit testing we'll take a large area or calculate per-card
        TableauPile tp = gameModel.getTableauPiles().get(index);
        int height = Math.max(CardRenderer.CARD_HEIGHT, CardRenderer.CARD_HEIGHT + (tp.size() - 1) * TABLEAU_OFFSET_Y);
        return new Rectangle(x, y, CardRenderer.CARD_WIDTH, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        renderBoard(g2);
        renderDraggedCards(g2);
    }

    private void renderBoard(Graphics2D g2) {
        // Stock and Waste
        Rectangle stockRect = getStockBounds();
        if (gameModel.getStockPile().isEmpty()) {
            cardRenderer.drawEmptyPile(g2, stockRect.x, stockRect.y);
        } else {
            cardRenderer.drawCard(g2, gameModel.getStockPile().getTopCard(), stockRect.x, stockRect.y);
        }

        Rectangle wasteRect = getWasteBounds();
        if (!gameModel.getWastePile().isEmpty()) {
            List<Card> cards = gameModel.getWastePile().getCards();
            // Don't draw the top card if it's being dragged
            if (sourcePile != gameModel.getWastePile()) {
                cardRenderer.drawCard(g2, cards.get(cards.size() - 1), wasteRect.x, wasteRect.y);
            } else if (cards.size() > 1) {
                cardRenderer.drawCard(g2, cards.get(cards.size() - 2), wasteRect.x, wasteRect.y);
            }
        } else {
            cardRenderer.drawEmptyPile(g2, wasteRect.x, wasteRect.y);
        }

        // Foundations
        for (int i = 0; i < 4; i++) {
            Rectangle rect = getFoundationBounds(i);
            FoundationPile fp = gameModel.getFoundationPiles().get(i);
            if (fp.isEmpty()) {
                cardRenderer.drawEmptyPile(g2, rect.x, rect.y);
            } else {
                if (sourcePile != fp) {
                    cardRenderer.drawCard(g2, fp.getTopCard(), rect.x, rect.y);
                } else if (fp.size() > 1) {
                    cardRenderer.drawCard(g2, fp.getCards().get(fp.size() - 2), rect.x, rect.y);
                }
            }
        }

        // Tableau
        for (int i = 0; i < 7; i++) {
            Rectangle rect = getTableauBounds(i);
            TableauPile tp = gameModel.getTableauPiles().get(i);
            int ty = rect.y;
            if (tp.isEmpty()) {
                cardRenderer.drawEmptyPile(g2, rect.x, ty);
            } else {
                int limit = tp.size();
                if (sourcePile == tp) {
                    limit -= draggedCards.size();
                }
                for (int j = 0; j < limit; j++) {
                    cardRenderer.drawCard(g2, tp.getCards().get(j), rect.x, ty);
                    ty += TABLEAU_OFFSET_Y;
                }
                if (limit == 0 && sourcePile == tp) {
                    cardRenderer.drawEmptyPile(g2, rect.x, rect.y);
                }
            }
        }
    }

    private void renderDraggedCards(Graphics2D g2) {
        if (sourcePile != null && !draggedCards.isEmpty()) {
            int x = dragPosition.x - dragOffset.x;
            int y = dragPosition.y - dragOffset.y;
            for (Card card : draggedCards) {
                cardRenderer.drawCard(g2, card, x, y);
                y += TABLEAU_OFFSET_Y;
            }
        }
    }
}
