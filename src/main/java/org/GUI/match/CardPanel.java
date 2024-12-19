package org.GUI.match;

import org.model.cards.Card;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class CardPanel extends JPanel implements MouseListener {


    Card card;

    private static final int width = 162;
    private static final int height = 302;

    MatchPanel matchPanel;

    public CardPanel (MatchPanel matchPanel, Card card){
        this.matchPanel = matchPanel;

        this.card = card;

        this.setPreferredSize(new Dimension(width, height));
        this.setOpaque(false);
        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.addMouseListener(this);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(matchPanel.gallery.cards.get(card.identifier()), 0,0, 150, 300, null);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        matchPanel.controller.chooseCard(card);
        matchPanel.updateAll();
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
