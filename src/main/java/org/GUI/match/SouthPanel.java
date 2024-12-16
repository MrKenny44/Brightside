package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;

import javax.swing.*;
import java.awt.*;

public class SouthPanel extends JPanel {

    Gallery gallery;
    MatchController controller;
    CardsPanel cardsPanel;
    public SouthPanel(Gallery gallery, MatchController controller)
    {
        this.controller = controller;
        this.gallery = gallery;
        this.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setOpaque(false);

        this.cardsPanel = new CardsPanel(gallery, controller);

        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        this.add(cardsPanel);
    }

    public void updateSouthPanel()
    {
        this.cardsPanel.updateCards();
    }
}


