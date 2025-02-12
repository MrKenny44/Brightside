package org.GUI.match;


import org.GUI.Gallery;
import org.controller.MatchController;
import org.model.matchConfig.Loadout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SouthPanel extends JPanel {


    private final CardsPanel cardsPanel;
    private final Gallery gallery = Gallery.galleryInstance();
    private final JLabel drawPileNumber = new JLabel();
    private final JLabel discardPileNumber = new JLabel();

    private final MatchController controller;


    public SouthPanel(MatchPanel matchPanel, MatchController controller)
    {
        this.controller = controller;
        this.setLayout(new BorderLayout());
        this.setOpaque(false);

        this.cardsPanel = new CardsPanel(matchPanel);

        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        this.add(cardsPanel, BorderLayout.CENTER);
        this.add(configPile("Deck", drawPileNumber), BorderLayout.EAST);
        this.add(configPile("Ablagestapel", discardPileNumber), BorderLayout.WEST);
        updatePiles();
    }

    private JPanel configPile(String text, JLabel label)
    {
        JPanel pile = pilePanel(text);
        JPanel innerPanel = new JPanel();
        innerPanel.setOpaque(false);
        JPanel drawPile = new JPanel();
        drawPile.setPreferredSize(new Dimension(
                gallery.scaleWidth(80),
                gallery.scaleHeight(150)
        ));

        drawPile.setBorder(new EmptyBorder(
                gallery.scaleHeight(0),
                gallery.scaleWidth(100),
                gallery.scaleHeight(0),
                gallery.scaleWidth(100)
        ));
        drawPile.setBackground(Color.GRAY);
        drawPile.add(label);
        innerPanel.add(drawPile);
        pile.add(innerPanel, BorderLayout.CENTER);
        return pile;
    }

    private JPanel pilePanel(String text)
    {
        JPanel pile = new JPanel();
        pile.setLayout(new BorderLayout());
        pile.setOpaque(false);
        pile.setPreferredSize(new Dimension(
                gallery.scaleWidth(400),
                gallery.scaleHeight(250)
        ));
        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(gallery.getFont("scoreboardHeaderFont"));
        textLabel.setForeground(Color.BLACK);
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textPanel.add(textLabel);
        pile.add(textPanel, BorderLayout.NORTH);
        return pile;
    }

    private void updatePiles()
    {
        Loadout loadout = controller.getCurrentPlayer().getLoadout();
        int drawPileSize = loadout.getDrawPile().size();
        int discardPileSize = loadout.getDiscardPile().size();

        drawPileNumber.setText(""+drawPileSize);
        discardPileNumber.setText(""+discardPileSize);
        this.revalidate();
        this.repaint();
    }

    public void updateSouthPanel()
    {
        this.cardsPanel.updateCards();
        updatePiles();
    }
}


