package org.gui.menu;

import org.gui.util.botconfig.BotConfigElement;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BotInfoDialog extends JDialog
{

    public BotInfoDialog(List<BotConfigElement> botConfigElements)
    {
        setSize(700, 400);
        setLocationRelativeTo(null);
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
                nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
                nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JTextArea descArea = new JTextArea(botConfigElement.description());
                descArea.setLineWrap(true);
                descArea.setWrapStyleWord(true);
                descArea.setEditable(false);
                descArea.setFocusable(false);
                descArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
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
