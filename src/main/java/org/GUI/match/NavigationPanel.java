package org.GUI.match;

import org.GUI.Gallery;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NavigationPanel extends JPanel
{
    Gallery gallery = Gallery.galleryInstance();
    public NavigationPanel(MatchPanel matchPanel)
    {

        this.setLayout(new FlowLayout(FlowLayout.LEFT));

        this.setOpaque(false);
        JButton back = createButton("Hauptmenü", new Color(255, 255, 255), new Color(255, 255, 255));
        back.setIcon(gallery.getIcon(1));
        back.addActionListener(_ -> {
            matchPanel.windowManager.closeSaveSlotsDialog();
            matchPanel.windowManager.closeManualDialog();
            matchPanel.windowManager.lockMenu();
            matchPanel.windowManager.showMenu();
        });

        JButton save = createButton("Spiel speichern", new Color(255, 255, 255),
                new Color(255, 255, 255));
        save.setIcon(gallery.getIcon(4));
        save.addActionListener(_ -> matchPanel.windowManager.showSaveSlots());
        JButton rules = createButton("Spielregeln", new Color(255, 255, 255),
                new Color(255, 255, 255));
        rules.setIcon(gallery.getIcon(2));
        rules.addActionListener(_ -> matchPanel.windowManager.showManuel());
        JButton reverse = createButton("Zug zurücksetzen", new Color(255, 255, 255),
                new Color(255, 255, 255));
        reverse.setIcon(gallery.getIcon(0));
        reverse.addActionListener(_ -> matchPanel.resetTurn());
        JButton endTurn = createButton("Zug beenden", new Color(255, 255, 255),
                new Color(255, 255, 255));
        endTurn.setIcon(gallery.getIcon(3));
        endTurn.addActionListener(_ -> matchPanel.endTurn());

        JButton transcriptToClipboard = createButton("Transkript", new Color(255, 255, 255),
                new Color(255, 255, 255));
        endTurn.setIcon(gallery.getIcon(3));
        endTurn.addActionListener(_ -> matchPanel.transcriptToClipboard());


        this.add(back);
        this.add(save);
        this.add(rules);
        this.add(reverse);
        this.add(endTurn);
        this.add(transcriptToClipboard);
    }

    JButton createButton(String buttonTxt, Color backgroundColor, Color borderColor)
    {
        JButton button = new JButton(buttonTxt);
        button.setBackground(backgroundColor);
        button.setFont(gallery.getFont("ButtonFont"));
        button.setBorder(new LineBorder(borderColor));
        button.setPreferredSize(new Dimension(
                gallery.scaleWidth(200),
                gallery.scaleHeight(40)));
        button.setFocusPainted(false);
        button.addMouseListener(new MouseAdapter()
        {
            public void mouseEntered(MouseEvent e)
            {
                button.setBorder(new LineBorder(new Color(255, 255, 255)));
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                button.setBackground(new Color(0, 76, 108));
                button.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e)
            {
                button.setBorder(new LineBorder(borderColor));
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                button.setBackground(backgroundColor);
                button.setForeground(Color.BLACK);
            }
        });
        return button;
    }
}
