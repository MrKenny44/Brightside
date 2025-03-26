package org.GUI.match;

import org.model.cards.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CardsPanel extends JPanel
{

    private static final int SCROLL_INCREMENT = 30;

    private final MatchPanel matchPanel;
    private JPanel innerPanel;

    public CardsPanel(MatchPanel matchPanel)
    {
        this.matchPanel = matchPanel;
        this.setLayout(new BorderLayout());
        this.setOpaque(false);
        setup();
        updateCards();
    }

    private void setup()
    {
        innerPanel = new JPanel();
        innerPanel.setOpaque(false);

        JScrollPane jspPane = new JScrollPane(innerPanel);
        jspPane.setOpaque(false);

        jspPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        jspPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        jspPane.getViewport().setOpaque(false);
        JScrollBar horizontal = jspPane.getHorizontalScrollBar();
        horizontal.setVisible(false);
        horizontal.setUnitIncrement(SCROLL_INCREMENT);
        horizontal.setOpaque(false);
        this.add(jspPane);
    }

    public void updateCards()
    {
        List<Card> playerHand = matchPanel.getCurrentHand();

        innerPanel.removeAll();

        for(Card c: playerHand)
        {
            innerPanel.add(new CardPanel(this.matchPanel, c));
        }
        this.revalidate();
        this.repaint();
    }
}
