package org.GUI.match;


import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NavigationPanel extends JPanel
{

    JButton back;
    JButton save;
    JButton rules;
    JButton reverse;
    JButton endTurn;


    public NavigationPanel(MatchPanel matchPanel)
    {

        this.setLayout(new FlowLayout(FlowLayout.LEFT));

        this.setOpaque(false);
        back = createButton("Zurück ins Hauptmenü", new Color(255, 213, 213),new Color(255, 51, 51));

        back.addActionListener( e -> {
            System.out.println("zurück ins Menu");
            matchPanel.windowManager.lockMenue();
            matchPanel.windowManager.showMenue();
        });

        save = createButton("Spiel speichern", new Color(255, 255, 255),new Color(255, 255, 255));
        save.addActionListener(e -> {
                System.out.println("Spiel speichern");
                // GOTO Speichern View
                matchPanel.windowManager.showSaveSlots();
        });

        rules = createButton("Spielregeln", new Color(255, 255, 255),new Color(255, 255, 255));
        rules.addActionListener(e -> {
                System.out.println("Spielregeln");
                matchPanel.windowManager.showManuel();
        });
        reverse = createButton("Zug zurücksetzen", new Color(255, 255, 255),new Color(255, 255, 255));
        reverse.addActionListener(e -> {
                System.out.println("Zug zurücksetzen");
                matchPanel.controller.resetTurn();
                matchPanel.updateAll();
                // DO MEMENTO
        });
        endTurn = createButton("Zug beenden", new Color(255, 255, 255),new Color(255, 255, 255));
        endTurn.addActionListener(e -> {
                System.out.println("Zug beenden");
                matchPanel.controller.endTurn();
                matchPanel.updateAll();
                // END TURN
        });
        this.add(back);
        this.add(save);
        this.add(rules);
        this.add(reverse);
        this.add(endTurn);
    }

    JButton createButton(String buttonTxt, Color backgroundColor, Color borderColor)
    {
        JButton button = new JButton(buttonTxt);
        button.setBackground(backgroundColor);
        button.setBorder(new LineBorder(borderColor));
        button.setPreferredSize(new Dimension(140,40));
        button.setFocusPainted(false);
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBorder(new LineBorder(new Color(255, 255, 255)));
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                button.setBackground(new Color(0, 76, 108));
                button.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                button.setBorder(new LineBorder(borderColor));
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                button.setBackground(backgroundColor);
                button.setForeground(Color.BLACK);
            }
        });

        return button;
    }


}
