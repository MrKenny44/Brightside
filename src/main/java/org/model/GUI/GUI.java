package org.model.GUI;
import org.model.Match;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Dimension;

public class GUI extends JFrame
{

    public static void main(String[] args)
    {
        GUI gui = new GUI();
        JPanel mainPanel = new JPanel();
        mainPanel.setSize(500,500);

        gui.add(mainPanel);
        gui.pack();
    }

    public GUI()
    {
        this.setPreferredSize(new Dimension(500,500));
        this.setVisible(true);
    }
}
