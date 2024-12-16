package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;

import javax.swing.*;
import java.awt.*;

public class SouthPanel extends JPanel {

    Gallery gallery;
    MatchController controller;
    public SouthPanel(Gallery gallery, MatchController controller)
    {
        this.controller = controller;
        this.gallery = gallery;
        this.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setOpaque(false);

        CardsPanel cardsPanel = new CardsPanel(gallery, controller);

        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        right.setPreferredSize(new Dimension(300, 300));
        this.add(cardsPanel);
        //this.add(right);
    }
}


