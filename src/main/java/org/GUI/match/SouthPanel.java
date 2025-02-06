package org.GUI.match;


import javax.swing.*;
import java.awt.*;

public class SouthPanel extends JPanel {


    private final CardsPanel cardsPanel;

    public SouthPanel(MatchPanel matchPanel)
    {

        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setOpaque(false);

        this.cardsPanel = new CardsPanel(matchPanel);

        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        this.add(cardsPanel);
    }

    public void updateSouthPanel()
    {
        this.cardsPanel.updateCards();
    }
}


