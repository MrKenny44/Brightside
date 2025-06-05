package org.gui.menu;

import javax.swing.*;
import java.awt.*;

import java.util.List;
import java.util.Map;

public class Test extends JDialog {

    // Einfacher Datenträger
    public record BotInfo(String displayName, String strategyDescription) {}

    public Test(Map<String, List<BotInfo>> computerPlayers) {

        setSize(500, 400);
        setLocationRelativeTo(null);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Durch alle Bot-Typen iterieren
        for (Map.Entry<String, List<BotInfo>> entry : computerPlayers.entrySet()) {
            for (BotInfo bot : entry.getValue()) {
                JLabel nameLabel = new JLabel(bot.displayName());
                nameLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
                nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

                JTextArea descArea = new JTextArea(bot.strategyDescription());
                descArea.setLineWrap(true);
                descArea.setWrapStyleWord(true);
                descArea.setEditable(false);
                descArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
                descArea.setBackground(contentPanel.getBackground());
                descArea.setAlignmentX(Component.LEFT_ALIGNMENT);

                contentPanel.add(nameLabel);
                contentPanel.add(Box.createVerticalStrut(4));
                contentPanel.add(descArea);
                contentPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        setContentPane(scrollPane);
    }


    // Beispielaufruf
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            Map<String, List<BotInfo>> bots = Map.of(
                    "ClosedBot", List.of(
                            new BotInfo("MaximizeGain", "Dieser Gegner setzt alles daran, so schnell wie möglich ins Ziel zu kommen.\nEr beachtet seine Mitspieler kaum."),
                            new BotInfo("MaximizePain", "Dieser Gegner setzt alles daran, so viel Schaden wie möglich bei seinen Mitstreitern zu verursachen.\nEr hat keinerlei Gewinnabsicht sondern bleibt stets in der Nähe der anderen Schiffe.")
                    ),
                    "AdaptiveBot", List.of(
                            new BotInfo("StateBased", "Dieser Gegner variiert seine Strategie abhängig von der Situation auf dem Spielfeld. Somit vereint er das Vorgehen von MaximizeGain und MaximizePain.")
                    )
            );

            Test dialog = new Test(bots);
            dialog.setVisible(true);
        });
    }
}

