package org.GUI.match.saveSlots;

import org.GUI.windowManager.WindowManager;

import javax.swing.*;
import java.awt.*;


public class SaveSlotsDialog extends JDialog {
    int numOfSlots = 5;
    WindowManager windowManager;

    public SaveSlotsDialog(WindowManager windowManager){
        this.windowManager = windowManager;

        this.setTitle("Speicherstände");
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setSize(300, 400);
        JPanel slotsPanel = new JPanel();
        slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));

        for (int i = 0; i < this.numOfSlots; i++) {
            slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // nach von Oben

            JButton slotButton = new JButton("Slot " + (i+1) + " (frei)");
            slotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            slotButton.addActionListener(e -> saveSlot(e.getSource()));
            slotsPanel.add(slotButton);

            slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Abstand zwischen den Slots
        }

        this.add(slotsPanel);
        this.setVisible(true);

    }

    public void saveSlot(Object buttonObj){
        if (buttonObj == null){
            return;
        }
        JButton button = (JButton) buttonObj;

        String digit = determineSaveSlotDigit(button);
        windowManager.saveGame(digit);
    }
    private String determineSaveSlotDigit(JButton button){
        return ("" + button.getText().charAt(5));
    }


}