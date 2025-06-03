package org.gui.menu;

import org.gui.util.Gallery;
import org.gui.util.GameFonts;

import javax.swing.*;
import java.awt.*;

public class PlayerSetting extends JPanel
{
    private String playerType;
    private String botType;

    public PlayerSetting(Gallery gallery, int playerIndex, String[] computerPlayerPossibilities)
    {
        JPanel playerPanel = new JPanel();
        playerPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        playerPanel.setPreferredSize(new Dimension(gallery.scaleWidth(570), gallery.scaleHeight(40)));
        JLabel playerLabel = new JLabel("Spieler " + playerIndex);
        playerLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        playerPanel.add(playerLabel);
        String[] playerPossibilities = new String[] {"Nicht ausgewählt","Mensch", "CPU"};
        JComboBox<String> playerTypeComboBox = new JComboBox<>(playerPossibilities);
        playerPanel.add(playerTypeComboBox);
        JLabel enemyLabel = new JLabel("Gegnertyp");
        enemyLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_FONT));
        playerPanel.add(enemyLabel);
        enemyLabel.setVisible(false);
        JComboBox<String> cpuTypeComboBox = new JComboBox<>(computerPlayerPossibilities);
        playerPanel.add(cpuTypeComboBox);
        cpuTypeComboBox.setVisible(false);

        playerTypeComboBox.addActionListener( _ -> {
            int currentChoiceIndex = playerTypeComboBox.getSelectedIndex();
            enemyLabel.setVisible(currentChoiceIndex == 2);
            cpuTypeComboBox.setVisible(currentChoiceIndex == 2);
            if(currentChoiceIndex == 1)
            {
                botType = "";
            }
            if(currentChoiceIndex == 0)
            {
                playerType = "";
                botType = "";
            } else
            {
                playerType = (String) playerTypeComboBox.getSelectedItem();
            }

        });
        cpuTypeComboBox.addActionListener(_ -> {
            botType = (String) cpuTypeComboBox.getSelectedItem();;
        });
    }

    public String playerType()
    {
        return playerType;
    }

    public String botType()
    {
        return botType;
    }

}
