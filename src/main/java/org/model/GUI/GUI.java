package org.model.GUI;
import org.model.Match;
import org.model.Setup;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Dimension;

public class GUI extends JFrame
{
    public static void main(String[] args)
    {
        GUI gui = new GUI();
        MenuePanel menuePanel = new MenuePanel(gui);
        gui.add(menuePanel);
        gui.pack();
        gui.setVisible(true);
    }

    public GUI()
    {
        this.setPreferredSize(new Dimension(800, 500));
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

}
