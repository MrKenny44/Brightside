package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.util.GameFonts;
import org.gui.util.botconfig.BotConfigElement;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

public class BotInfoDialog extends JDialog
{

    Gallery gallery = Gallery.galleryInstance();

    public BotInfoDialog(List<BotConfigElement> botConfigElements)
    {
        this.setSize(gallery.scaleWidth(700),  gallery.scaleHeight(700));
        this.setLocationRelativeTo(null);
        BufferedImage image = Gallery.loadPicture("/icons/Safe.png");
        this.setIconImage(image);
        createDialog(botConfigElements);
    }

    void createDialog(List<BotConfigElement> botConfigElements)
    {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (BotConfigElement botConfigElement : botConfigElements)
        {
            JLabel nameLabel = new JLabel(botConfigElement.displayName());
            nameLabel.setFont(gallery.getFont(GameFonts.MENU_FONT));
            nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JTextArea descArea = new JTextArea(botConfigElement.description());
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setEditable(false);
            descArea.setFocusable(false);
            descArea.setFont(gallery.getFont(GameFonts.MANUAL_FONT));
            descArea.setBackground(contentPanel.getBackground());
            descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

            contentPanel.add(nameLabel);
            contentPanel.add(Box.createVerticalStrut(4));
            contentPanel.add(descArea);
            contentPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        setContentPane(scrollPane);

    }

    void showDialog()
    {
        this.setVisible(true);
    }

    void closeDialog()
    {
        this.setVisible(false);
    }


}
