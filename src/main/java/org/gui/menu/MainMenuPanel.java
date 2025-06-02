package org.gui.menu;

import org.gui.match.NavigationPanel;
import org.gui.util.Gallery;
import org.gui.windowManager.WindowManager;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static org.gui.util.GameFonts.MENU_FONT;


public class MainMenuPanel extends JPanel {

    WindowManager windowManager;

    public MainMenuPanel(WindowManager windowManager) {
        this.windowManager = windowManager;

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(Box.createVerticalGlue());
        this.add(Box.createVerticalGlue());

        JPanel buttonContainer = new JPanel();
        buttonContainer.setLayout(new BoxLayout(buttonContainer, BoxLayout.X_AXIS));


        JPanel buttonPanel = configureButtons();
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.add(buttonPanel);
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.add(Box.createHorizontalGlue());
        buttonContainer.setOpaque(false);

        this.add(buttonContainer);
        this.add(Box.createVerticalGlue());
        this.setOpaque(false);
    }

    private JPanel configureButtons()
    {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(12, 1));

        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton localButton = createButton("Lokal spielen", e -> windowManager.showMenu(MenuType.LOCAL));
        buttonPanel.add(localButton);

        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton onlineButton = createButton("Online spielen", e -> windowManager.showMenu(MenuType.ONLINE));
        buttonPanel.add(onlineButton);

        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton manualButton = createButton("Spielanleitung", e -> windowManager.showManuel());
        buttonPanel.add(manualButton);

        buttonPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton exitButton = createButton("Beenden", e -> System.exit(0));
        buttonPanel.add(exitButton);

        buttonPanel.setOpaque(false);
        return buttonPanel;
    }


    private JButton createButton(String text, ActionListener listener)
    {
        Gallery gallery = Gallery.galleryInstance();
        JButton button = new JButton(text);
        button.addActionListener(listener);

        button.setPreferredSize(new Dimension(gallery.scaleWidth(400), gallery.scaleHeight(40)));
        button.setBackground(Color.WHITE);
        button.setBorder(new LineBorder(Color.WHITE));
        button.setFocusPainted(false);
        button.setFont(gallery.getFont(MENU_FONT));

        button.addMouseListener(new MouseAdapter()
        {
            public void mouseEntered(MouseEvent e)
            {
                button.setBorder(new LineBorder(Color.WHITE));
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                button.setBackground(new Color(0, 76, 108));
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(MouseEvent e)
            {
                button.setBorder(new LineBorder(Color.WHITE));
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                button.setBackground(Color.WHITE);
                button.setForeground(Color.BLACK);
            }
        });
        return button;
    }


}
