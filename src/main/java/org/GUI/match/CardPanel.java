package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;
import org.model.Match;
import org.model.cards.Card;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class CardPanel extends JPanel implements MouseListener {

    Gallery gallery;
    Card card;
    MatchController controller;

    private static final int width = 162;
    private static final int height = 302;

    public CardPanel (Gallery gallery, Card card, MatchController controller){
        this.gallery = gallery;
        this.card = card;
        this.controller = controller;
        this.setPreferredSize(new Dimension(width, height));
        this.setOpaque(false);
        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.addMouseListener(this);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(gallery.cards.get(card.identifier()), 0,0, 150, 300, null);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        controller.chooseCard(card);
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
