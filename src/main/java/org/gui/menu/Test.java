package org.gui.menu;

import javax.swing.*;
import java.awt.*;

public class Test {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JButton button = new JButton("Klick mich");

            // Runder Rahmen
            button.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2, true));
            button.setBackground(new Color(0x4DA6FF));
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);

            // Optional: größere Schrift
            button.setFont(new Font("Arial", Font.BOLD, 16));

            JFrame frame = new JFrame("Cooler Button");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 200);
            frame.setLayout(new FlowLayout());
            frame.add(button);
            frame.setVisible(true);
        });
    }
}

