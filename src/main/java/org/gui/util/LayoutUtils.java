package org.gui.util;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LayoutUtils
{

    public static Gallery gallery = Gallery.galleryInstance();

    private static final int BUTTON_WIDTH = 400;
    private static final int BUTTON_HEIGHT = 100;

    public static void addEmptyCellsHorizontal(JPanel panel, int amount)
    {
        for (int i = 0; i < amount; i++)
        {
            panel.add(Box.createHorizontalGlue());
        }
    }

    public static void addEmptyCellsVertical(JPanel panel, int amount)
    {
        for (int i = 0; i < amount; i++)
        {
            panel.add(Box.createVerticalGlue());
        }
    }

    public static void packagePanelHorizontally(JPanel parentPanel,
                                         JPanel panel,
                                         int marginLeft, int marginRight)
    {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.X_AXIS));

        addEmptyCellsHorizontal(container,marginLeft);
        container.add(panel);
        addEmptyCellsHorizontal(container, marginRight);
        container.setOpaque(false);

        parentPanel.add(container);
    }

    public static JButton configureButton(String text,
                                          ActionListener listener,
                                          int width, int height,
                                          Font font)
    {
        Gallery gallery = Gallery.galleryInstance();
        JButton button = new JButton(text);
        button.addActionListener(listener);

        button.setPreferredSize(new Dimension(gallery.scaleWidth(width),
            gallery.scaleHeight(height)));
        button.setBackground(Color.WHITE);
        button.setBorder(new BevelBorder(BevelBorder.RAISED));
        button.setFocusPainted(false);
        button.setFont(font);
        Color fontColor = button.getForeground();

        button.addMouseListener(new MouseAdapter()
        {
            public void mouseEntered(MouseEvent e)
            {
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
                button.setBackground(new Color(0, 76, 108));
                button.setForeground(Color.WHITE);
            }

            public void mouseExited(MouseEvent e)
            {
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                button.setBackground(Color.WHITE);
                button.setForeground(fontColor);
            }
        });
        return button;
    }

    public static JButton configureButton(String text)
    {
        JButton b = new JButton(text);
        b.setPreferredSize(
                new Dimension(
                        gallery.scaleWidth(BUTTON_WIDTH),
                        gallery.scaleHeight(BUTTON_HEIGHT)));
        b.setFont(gallery.getFont(GameFonts.MENU_FONT));
        b.setForeground(Color.BLACK);
        return b;
    }

    public static String createJLabelText(String... lines)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("<html>");
        for (String line : lines)
        {
            sb.append("&nbsp;").append(line).append("<br>");
        }
        sb.append("</html>");
        return sb.toString();
    }

    public static JLabel configureLabel(String text)
    {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(gallery.getFont(GameFonts.MENU_FONT));
        label.setForeground(Color.BLACK);
        return label;
    }

    public static JButton configureInvisibleButton(String text,
                                                   int width, int height,
                                                   GameFonts gameFont)
    {
        JButton b = new JButton(text);
        b.setFont(gallery.getFont(gameFont));
        b.setForeground(Gallery.DARK_BLUE_TEXT); // Textfarbe
        b.setContentAreaFilled(false); // Kein Hintergrund
        b.setBorderPainted(false);     // Kein Rahmen
        b.setFocusPainted(false);      // Kein Fokusrahmen
        b.setOpaque(false);            // Transparenz sicherstellen
        b.setBorder(null);             // Entfernt jegliche Ränder
        b.setFocusable(false);         // Kein Fokusverhalten
        b.setPreferredSize(new Dimension(gallery.scaleWidth(width), gallery.scaleHeight(height)));
        return b;
    }









}
