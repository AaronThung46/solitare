package com.solitaire;

import com.solitaire.model.GameModel;
import com.solitaire.ui.GamePanel;

import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Solitaire");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        GameModel model = new GameModel();
        GamePanel gamePanel = new GamePanel(model);
        
        setJMenuBar(createMenuBar(model, gamePanel));
        
        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private JMenuBar createMenuBar(GameModel model, GamePanel panel) {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        
        JMenuItem newGameItem = new JMenuItem("New Game");
        newGameItem.addActionListener(e -> {
            model.startNewGame();
            panel.repaint();
        });

        JMenuItem resetItem = new JMenuItem("Reset");
        resetItem.addActionListener(e -> {
            model.resetGame();
            panel.repaint();
        });
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(newGameItem);
        gameMenu.add(resetItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        
        return menuBar;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
