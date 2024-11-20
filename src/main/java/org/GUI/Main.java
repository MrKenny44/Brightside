package org.GUI;

import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    static int screenWidth;
    public static final int screenHeight = 660;


    public static void main(String[] args)
    {

        int boardWidth = 12;    // MIN = 10, MAX = 26
        int boardHeight = 5;    // MIN = 3, MAX = 9
        screenWidth = Math.min(boardWidth * 48 + 15, Toolkit.getDefaultToolkit().getScreenSize().width);
        Main gui = new Main();
        MatchPanel matchPanel = new MatchPanel(boardWidth,boardHeight);
        gui.add(matchPanel);
        gui.pack();
        gui.setVisible(true);
    }

    public Main()
    {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setResizable(false);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

}
