package org.GUI;

import javax.swing.*;
import java.awt.*;


public class MatchPanel extends JPanel
{

    int windowWidth, windowHeight;
    NavigationPanel navPanel;
    CardsPanel cardsPanel;
    BoardPanel boardPanel;

    /**
     * TODO: https://docs.oracle.com/javase/tutorial/uiswing/layout/gridbag.html
     */

    public MatchPanel(int boardWidth, int boardHeight, int windowWidth, int windowHeight)
    {
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;


        navPanel = new NavigationPanel();
        cardsPanel = new CardsPanel();
        boardPanel = new BoardPanel(boardWidth,boardHeight, windowWidth, windowHeight);
        this.setLayout(new GridBagLayout());
        //this.setBackground(new Color(12, 86, 136));
        this.setBackground(new Color(145, 111, 86));
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(navPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.gridheight = 3;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        //gbc.anchor = GridBagConstraints.CENTER;
        this.add(boardPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.gridheight = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(new JButton(), gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.gridheight = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10,10,10,10);
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(cardsPanel, gbc);

        gbc.gridx = 2;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        this.add(new JButton(), gbc);

    }


}
