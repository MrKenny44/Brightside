package org.GUI.match;

import javax.swing.*;
import java.awt.*;

public class SouthPanel extends JPanel {

    public SouthPanel() {

        this.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();

        CardsPanel cardsPanel = new CardsPanel();

        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        right.setPreferredSize(new Dimension(300, 300));
        this.add(cardsPanel);
        //this.add(right);


    }

}


