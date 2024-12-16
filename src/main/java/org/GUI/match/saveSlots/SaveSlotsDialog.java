package org.GUI.match.saveSlots;

import javax.swing.*;
import java.awt.*;

public class SaveSlotsDialog extends JDialog {
    int numOfSlots = 5;

    public SaveSlotsDialog(){
        this.setTitle("Speicherstände");
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setSize(300, 400);
        JPanel slotsPanel = new JPanel();
        slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));

        for (int i = 0; i < this.numOfSlots; i++) {
            slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // nach von Oben

            JButton slotButton = new JButton("Slot " + i + " (frei)");
            slotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            slotsPanel.add(slotButton);

            slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Abstand zwischen den Slots
        }

        this.add(slotsPanel);
        this.setVisible(true);

    }

    public static void main(String[] args) {

        SaveSlotsDialog frame = new SaveSlotsDialog();
    }
}