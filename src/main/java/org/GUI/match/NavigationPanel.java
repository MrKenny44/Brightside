package org.GUI.match;

import org.GUI.util.Gallery;
import org.GUI.util.GameFonts;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class NavigationPanel extends JPanel
{
    private static final Color BACKGROUND_BUTTON_COLOR = new Color(255, 255, 255);
    private static final Color BOARDER_BUTTON_COLOR = new Color(255, 255, 255);
    private static final Color MOUSE_ENTERED_BUTTON_COLOR = new Color(0, 76, 108);
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 40;

    Gallery gallery = Gallery.galleryInstance();
    public NavigationPanel(MatchPanel matchPanel)
    {

        this.setLayout(new FlowLayout(FlowLayout.LEFT));

        this.setOpaque(false);
        JButton back = createButton("Hauptmenü");
        back.setIcon(gallery.getIcon(1));
        back.addActionListener(_ -> {
            matchPanel.windowManager.closeSaveSlotsDialog();
            matchPanel.windowManager.closeManualDialog();
            matchPanel.windowManager.lockMenu();
            matchPanel.windowManager.showMenu();
        });

        JButton save = createButton("Spiel speichern"
        );
        save.setIcon(gallery.getIcon(4));
        save.addActionListener(_ -> matchPanel.windowManager.showSaveSlots());
        JButton rules = createButton("Spielregeln"
        );
        rules.setIcon(gallery.getIcon(2));
        rules.addActionListener(_ -> matchPanel.windowManager.showManuel());
        JButton reverse = createButton("Zug zurücksetzen"
        );
        reverse.setIcon(gallery.getIcon(0));
        reverse.addActionListener(_ -> matchPanel.resetTurn());
        JButton endTurn = createButton("Zug beenden"
        );
        endTurn.setIcon(gallery.getIcon(3));
        endTurn.addActionListener(_ -> matchPanel.endTurn());

        JButton transcriptToClipboard = createButton("Transkript"
        );
        //transcriptToClipboard.setIcon(gallery.getIcon(3)); // choose your icon
        transcriptToClipboard.addActionListener(_ -> matchPanel.transcriptToClipboard());


        this.add(back);
        this.add(save);
        this.add(rules);
        this.add(reverse);
        this.add(endTurn);
        this.add(transcriptToClipboard);
    }

    JButton createButton(String buttonTxt)
    {
        JButton button = new JButton(buttonTxt);
        button.setBackground(NavigationPanel.BACKGROUND_BUTTON_COLOR);
        button.setFont(gallery.getFont(GameFonts.BUTTON_FONT));
        button.setBorder(new LineBorder(NavigationPanel.BOARDER_BUTTON_COLOR));
        button.setPreferredSize(new Dimension(
                gallery.scaleWidth(BUTTON_WIDTH),
                gallery.scaleHeight(BUTTON_HEIGHT)));
        button.setFocusPainted(false);
        button.addMouseListener(new MouseAdapter()
        {
            public void mouseEntered(MouseEvent e)
            {
                button.setBorder(new LineBorder(BOARDER_BUTTON_COLOR));
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                button.setBackground(MOUSE_ENTERED_BUTTON_COLOR);
                button.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e)
            {
                button.setBorder(new LineBorder(NavigationPanel.BOARDER_BUTTON_COLOR));
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                button.setBackground(NavigationPanel.BACKGROUND_BUTTON_COLOR);
                button.setForeground(Color.BLACK);
            }
        });
        return button;
    }
}
