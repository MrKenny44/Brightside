package org.gui.menu;

import javax.swing.*;
import java.awt.*;

public class Test {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Wert verändern mit Spinner");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 100);

            JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, 15, 1));
            // Startwert, min, max, Schrittgröße
// Eingabefeld deaktivieren:
            JComponent editor = spinner.getEditor();
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setEditable(false);      // verhindert Tippen
            tf.setFocusable(false);
            JPanel panel = new JPanel();
            panel.add(spinner);

            frame.add(panel);
            frame.setVisible(true);
        });
    }
}

