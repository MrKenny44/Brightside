package org.GUI.match.saveSlots;

import org.GUI.windowManager.WindowManager;

import javax.swing.*;
import java.awt.*;
import java.io.File;


public class SaveSlotsDialog extends JDialog {
    int numOfSlots = 5;
    WindowManager windowManager;
    JFileChooser fileChooser;

    public SaveSlotsDialog(WindowManager windowManager){
        this.windowManager = windowManager;
        fileChooser = new JFileChooser();

        this.setTitle("Speicherstände");
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setSize(300, 400);
        JPanel slotsPanel = new JPanel();
        slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));

        for (int i = 0; i < this.numOfSlots; i++) {
            int slotNum = (i+1);
            slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // nach von Oben

            JButton slotButton = new JButton("Slot " + slotNum);
            if (doesFileExist(""+slotNum)){
                slotButton.setText(slotButton.getText() + " (Überschreiben?)");
            }
            else{
                slotButton.setText(slotButton.getText() + " (Frei!)");
            }

            slotButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            slotButton.addActionListener(e -> saveSlot(e.getSource()));
            slotsPanel.add(slotButton);

            slotsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Abstand zwischen den Slots
        }

        JButton fileChooserButton = new JButton("Speicherstand erstellen");
        fileChooserButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        fileChooserButton.addActionListener(e -> fileChooserFunction(e.getSource()));

        slotsPanel.add(fileChooserButton);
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

    private boolean doesFileExist(String slotDigit){
        String filename = "saveSlot" + slotDigit + ".json";
        File file = new File("src/savefiles/"+filename);
        System.out.println(file.exists());
        return file.exists();
    }

    private String determineSaveSlotDigit(JButton button){
        return ("" + button.getText().charAt(5));
    }

    private void fileChooserFunction(Object src){
        int returnVal = fileChooser.showSaveDialog(null);
        if(returnVal == JFileChooser.APPROVE_OPTION) {
            windowManager.saveFileGame(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }


}