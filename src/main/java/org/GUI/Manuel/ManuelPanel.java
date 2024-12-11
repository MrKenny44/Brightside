package org.GUI.Manuel;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ManuelPanel extends JPanel
{
    private final static int border = 10;

    public ManuelPanel(String title, BufferedImage pic, String text){
        this.setPreferredSize(new Dimension(300, 100));
        this.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        this.setBackground(Color.LIGHT_GRAY);

        this.setLayout(new BorderLayout());
        JPanel titlePanel = new JPanel();
        titlePanel.add(new JLabel(title));
        this.add(titlePanel, BorderLayout.NORTH);

        JLabel picLabel = new JLabel();
        picLabel.setIcon(new ImageIcon(pic));
        this.add(picLabel, BorderLayout.CENTER);

        JLabel textLabel = new JLabel();
        textLabel.setText(text);
        this.add(textLabel, BorderLayout.SOUTH);
    }
}
