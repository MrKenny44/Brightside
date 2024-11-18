package org.GUI;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;

import static java.awt.GridBagConstraints.RELATIVE;

public class MatchPanel extends JPanel {
    NavigationPanel navPanel;
    CardsPanel cardsPanel;
    BoardPanel boardPanel;

    /**
     * TODO: https://docs.oracle.com/javase/tutorial/uiswing/layout/gridbag.html
     */

    public MatchPanel(int boardWidth, int boardHeight) {
        navPanel = new NavigationPanel();
        cardsPanel = new CardsPanel();
        boardPanel = new BoardPanel(boardWidth,boardHeight);
        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.weighty = 0.1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.EAST;
        this.add(navPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0,0,0,0);
        this.add(boardPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.1;
        gbc.weighty = 0.35;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10,10,10,10);
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(cardsPanel, gbc);

    }

}
