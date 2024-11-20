package org.GUI;

import javax.swing.*;
import java.awt.*;

public class CardsPanel extends JPanel
{

    public CardsPanel()
    {
        this.setLayout(new FlowLayout(FlowLayout.CENTER));

        for (int i = 1; i <= 12; i++)
        {
            JButton button = new JButton("Card " + i);
            button.setPreferredSize(new Dimension(50, 100));
            button.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            button.setMargin(new Insets(0, 10, 0, 10));
            this.add(button);
        }

    }

}
