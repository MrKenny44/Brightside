package org.gui.menu;

import org.gui.util.Gallery;
import org.model.board.RockSpawner;
import org.model.match.Setup;
import org.model.player.ComputerPlayer;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;


public class MatchConfigPanel extends JPanel
{
    int lanes = Setup.minimumBoardLane;
    int progress = Setup.minimumBoardProgress;
    List<ComputerPlayer> computerPlayerList;
    int playerCount;
    RockSpawner rockSpawner;

    Gallery gallery = Gallery.galleryInstance();


    public MatchConfigPanel()
    {
        this.setOpaque(false);
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        LayoutUtils.addEmptyCellsVertical(this, 1);
        LayoutUtils.packagePanelHorizontally(this, boardSettingsPanel(), 4, 1);
        LayoutUtils.addEmptyCellsVertical(this, 1);
    }

    JPanel boardSettingsPanel()
    {
        JPanel settingsContainer = new JPanel();
        settingsContainer.setLayout(new BorderLayout());
        settingsContainer.setBackground(new Color(213, 213, 213, 200));
        settingsContainer.setPreferredSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(800)));
        settingsContainer.setMaximumSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(800)));


        JPanel boardSettingsPanel = new JPanel();
        boardSettingsPanel.setPreferredSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(800)));
        boardSettingsPanel.setOpaque(false);
        boardSettingsPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        boardSettingsPanel.setBorder(new LineBorder(Color.black));
        JPanel progressPanel = spinnerPanel("Spielfeldlänge", progress, Setup.minimumBoardProgress, 25);
        JPanel progressPanel2 = spinnerPanel("Spielfeldbreite", lanes, Setup.minimumBoardLane, 10);
        boardSettingsPanel.add(progressPanel);
        boardSettingsPanel.add(progressPanel2);

        settingsContainer.add(boardSettingsPanel, BorderLayout.CENTER);
        settingsContainer.add(Box.createRigidArea(new Dimension(10, 0)), BorderLayout.EAST);
        settingsContainer.add(Box.createRigidArea(new Dimension(10, 0)), BorderLayout.WEST);
        settingsContainer.add(new JButton("Hello World"), BorderLayout.SOUTH);
        settingsContainer.add(new JLabel("Hello World"), BorderLayout.NORTH);


        return settingsContainer;
    }

    JPanel spinnerPanel(String label, int value, int min, int max)
    {
        JPanel spinnerPanel = new JPanel();
        spinnerPanel.setLayout(new GridLayout(1,3));
        spinnerPanel.setPreferredSize(new Dimension(gallery.scaleWidth(500), gallery.scaleHeight(40)));

        JLabel spinnerLabel = new JLabel(label);
        spinnerPanel.add(spinnerLabel);


        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        JComponent editor = spinner.getEditor();
        JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
        tf.setEditable(false);
        tf.setFocusable(false);
        spinnerPanel.add(spinner);

        return spinnerPanel;
    }



}
