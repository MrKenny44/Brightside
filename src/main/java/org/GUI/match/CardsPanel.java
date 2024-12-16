package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;
import org.model.cards.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CardsPanel extends JPanel
{
    List<Card> playerHand;

    MatchController controller;

    boolean init = true;
    int baseWidth;
    int baseHeight;
    Gallery gallery;

    public CardsPanel(Gallery gallery, MatchController controller)
    {
        this.controller = controller;
        this.gallery = gallery;
        this.setLayout(new FlowLayout());
        this.setPreferredSize(new Dimension(1200, 300));
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.setOpaque(false);
        updateCards();
    }

    public void updateCards()
    {
        playerHand = controller.getCurrentHand();

        for(Component c :this.getComponents())
        {
            this.remove(c);
        }

        for(Card c: playerHand)
        {
            this.add(new CardPanel(gallery, c, controller));
        }
        this.repaint();
        this.revalidate();
    }
}
