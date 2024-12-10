package org.GUI.match;

import org.GUI.windowManager.WindowManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MatchFrame extends JFrame {


    private WindowManager windowManager = null;

    public MatchFrame(WindowManager windowManager, int boardWidth, int boardHeight, int windowWidth, int windowHeight) {
        this.windowManager = windowManager;
        MatchPanel matchPanel = new MatchPanel(windowManager, boardWidth, boardHeight, windowWidth, windowHeight);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        MatchFrame.this,
                        "Möchten Sie das Fenster wirklich schließen?",
                        "Bestätigung",
                        JOptionPane.YES_NO_OPTION
                );
                if (result == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });


        this.add(matchPanel);
    }






}
