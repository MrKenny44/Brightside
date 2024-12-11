package org.GUI.Manual;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ManualPanel extends JPanel
{
    private final static int border = 10;

    public ManualPanel(String title, BufferedImage pic, String text){
        //this.setPreferredSize(new Dimension(300, 100));
        this.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        this.setBackground(Color.LIGHT_GRAY);

        this.setLayout(new BorderLayout());
        JPanel titlePanel = new JPanel();
        titlePanel.setBorder(BorderFactory.createEmptyBorder(border,border,border,border));
        titlePanel.add(new JLabel(title));
        this.add(titlePanel, BorderLayout.NORTH);

        JLabel picLabel = new JLabel();
        picLabel.setIcon(new ImageIcon(pic));
        this.add(picLabel, BorderLayout.CENTER);

        JTextArea textArea = new JTextArea();
        textArea.setText(text);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        this.add(textArea, BorderLayout.SOUTH);
    }
}
