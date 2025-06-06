package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.util.GameFonts;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static org.gui.util.GameFonts.MENU_FONT;

public class LayoutUtils
{

    static Gallery gallery = Gallery.galleryInstance();

    private static final int BUTTON_WIDTH = 400;
    private static final int BUTTON_HEIGHT = 100;

    static void addEmptyCellsHorizontal(JPanel panel, int amount)
    {
        for (int i = 0; i < amount; i++)
        {
            panel.add(Box.createHorizontalGlue());
        }
    }

    static void addEmptyCellsVertical(JPanel panel, int amount)
    {
        for (int i = 0; i < amount; i++)
        {
            panel.add(Box.createVerticalGlue());
        }
    }

    static void packagePanelHorizontally(JPanel parentPanel,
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

    static JButton configureStandardButton(String text, ActionListener listener)
    {
        Gallery gallery = Gallery.galleryInstance();
        JButton button = new JButton(text);
        button.addActionListener(listener);

        button.setPreferredSize(new Dimension(gallery.scaleWidth(400), gallery.scaleHeight(55)));
        button.setBackground(Color.WHITE);
        button.setBorder(new LineBorder(Color.WHITE));
        button.setFocusPainted(false);
        button.setFont(gallery.getFont(MENU_FONT));
        Color fontColor = button.getForeground();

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
                button.setForeground(fontColor);
            }
        });
        return button;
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



    public static JLabel configureLabel(String text)
    {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(gallery.getFont(GameFonts.MENU_FONT));
        label.setForeground(Color.BLACK);
        return label;
    }





}
