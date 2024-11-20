package org.GUI;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class NavigationPanel extends JPanel
{

    JButton back;
    JButton save;
    JButton rules;

    public NavigationPanel()
    {
        this.setLayout(new FlowLayout(FlowLayout.RIGHT));
        this.setBackground(new Color(230, 205, 129));
        back = createButton("Zurück ins Hauptmenü", new Color(255, 213, 213),new Color(255, 51, 51));
        back.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println("zurück ins Menu");
                // GOTO Hauptmenu
            }
        });
        save = createButton("Spiel speichern", new Color(255, 255, 255),new Color(255, 255, 255));
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println("Spiel speichern");
                // GOTO Speichern View
            }
        });
        rules = createButton("Spielregeln", new Color(255, 255, 255),new Color(255, 255, 255));
        rules.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println("Spielregeln");
                // GOTO Spielregeln
            }
        });
        this.add(back);
        this.add(save);
        this.add(rules);
    }

    JButton createButton(String buttonTxt, Color backgroundColor, Color borderColor)
    {
        JButton button = new JButton(buttonTxt);
        button.setBackground(backgroundColor);
        button.setBorder(new LineBorder(borderColor));
        button.setPreferredSize(new Dimension(140,40));
        button.setFocusPainted(false);
        return button;
    }


}
