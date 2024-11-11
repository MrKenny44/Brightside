package org.model.GUI;
import org.model.Setup;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;

public class MenuePanel extends JPanel
{
    Font font = new Font("Dialog", Font.BOLD, 50);

    public MenuePanel()
    {       
        this.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(4,0));
        JPanel buttonPanel = new JPanel(new BorderLayout());

        inputPanel.setPreferredSize(new Dimension(400,400));
        inputPanel.setMaximumSize(new Dimension(500,400));

        JLabel playerCountLabel = new JLabel("Spieler Anzahl:", JLabel.CENTER);
        playerCountLabel.setFont(font);
        JLabel mapSizeLabel = new JLabel("Kartengröße", JLabel.CENTER);
        mapSizeLabel.setFont(font);

        JTextField playerCountText = new JTextField();
        JTextField mapSizeText = new JTextField();

        JButton start = new JButton("Start");
        start.setPreferredSize(new Dimension(400,200));
        start.setFont(font);

        JButton close = new JButton("Beenden");
        close.setPreferredSize(new Dimension(400,200));
        close.setFont(font);


        inputPanel.add(playerCountLabel);
        inputPanel.add(playerCountText);
        inputPanel.add(mapSizeLabel);
        inputPanel.add(mapSizeText);

        buttonPanel.add(start, BorderLayout.EAST);
        buttonPanel.add(close, BorderLayout.WEST);

        this.add(inputPanel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);

    }
}