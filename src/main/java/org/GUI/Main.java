package org.GUI;

import org.GUI.match.MatchPanel;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    public static final int windowWidth = Math.min(1200, Toolkit.getDefaultToolkit().getScreenSize().width);
    public static final int windowHeight = Math.min(800, Toolkit.getDefaultToolkit().getScreenSize().height);;


    public static void main(String[] args)
    {

        int boardWidth = 22;    // 12, 18, 22W
        int boardHeight = 6;    // 4, 5, 6

        Main gui = new Main();
        MatchPanel matchPanel = new MatchPanel(boardWidth,boardHeight, windowWidth, windowHeight);
        gui.add(matchPanel);
        gui.pack();
        gui.setVisible(true);
    }

    public Main()
    {
        this.setPreferredSize(new Dimension(windowWidth, windowHeight));
        //this.setResizable(false);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

}
