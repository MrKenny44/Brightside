package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.util.GameFonts;
import org.botconfig.BotConfigElement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class BotInfoDialog extends JDialog {

    private final Gallery gallery = Gallery.galleryInstance();
    private final Color TRANSPARENT_GREY = new Color(213, 213, 213, 200);

    public BotInfoDialog(List<BotConfigElement> botConfigElements) {
        setTitle("Informationen über Computergegner");
        setIconImage(Gallery.loadPicture("/icons/Conf.png"));
        setModal(true);
        setSize(gallery.scaleWidth(700), gallery.scaleHeight(700));
        setLocationRelativeTo(null);
        setContentPane(buildContentPanel(botConfigElements));
    }

    private JScrollPane buildContentPanel(List<BotConfigElement> botConfigElements) {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        contentPanel.setBackground(Color.WHITE); // optional: heller Hintergrund


        for (BotConfigElement bot : botConfigElements) {
            JPanel botPanel = new JPanel();
            botPanel.setLayout(new BoxLayout(botPanel, BoxLayout.Y_AXIS));
            //botPanel.setBackground(Color.WHITE);
            botPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            botPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220)),
                    new EmptyBorder(10, 10, 10, 10)
            ));

            JLabel nameLabel = new JLabel(bot.displayName());
            nameLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
            nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);


            JTextArea descArea = new JTextArea(bot.description());
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setEditable(false);
            descArea.setFocusable(false);
            descArea.setFont(gallery.getFont(GameFonts.INFO_FONT));
            descArea.setForeground(Gallery.SIGNATURE_BLUE);
            descArea.setBackground(botPanel.getBackground());
            descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

            botPanel.add(nameLabel);
            botPanel.add(Box.createVerticalStrut(6));
            botPanel.add(descArea);

            contentPanel.add(botPanel);
            contentPanel.add(Box.createVerticalStrut(12));
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // smoother scroll
        return scrollPane;
    }

    public void showDialog() {
        setVisible(true);
    }
}
