package org.GUI.menu;

import org.GUI.Gallery;
import org.GUI.windowManager.WindowManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


public class Settings extends JDialog {
    private Integer playerAmount = 2;
    private Integer maxLane = 5;
    private Integer maxProgress = 8;

    WindowManager windowManager;
    private static final Gallery gallery = Gallery.galleryInstance();
    private final Font font = gallery.getFont("menuFont");


    public Settings(WindowManager windowManager){
        this.windowManager = windowManager;
        this.setAlwaysOnTop(true);
        this.setTitle("Einstellungen");
        this.setSize(300, 400);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                windowManager.closeGameSettings();
            }
        });


        JPanel inputElements = new JPanel();


        JPanel playerCountPanel = new JPanel();
        JLabel playerCountLabel = configureLabel("Spieleranzahl");
        JPanel playerRadioPanel = createPlayerRadioPanel();

        playerCountPanel.add(playerCountLabel);
        playerCountPanel.add(playerRadioPanel);

        JPanel mapSizePanel = new JPanel();
        JLabel mapSizeLabel = configureLabel("Kartengröße");
        JPanel mapRadioPanel =  createMapRadioPanel();
        mapSizePanel.add(mapSizeLabel);
        mapSizePanel.add(mapRadioPanel);

        JButton startNewGameButton = new JButton("Spiel starten");
        startNewGameButton.addActionListener(_ -> this.startGame());


        inputElements.add(playerCountPanel, BorderLayout.NORTH);
        inputElements.add(mapSizePanel, BorderLayout.CENTER);
        inputElements.add(startNewGameButton, BorderLayout.SOUTH);

        this.add(inputElements);

    }

    public void startGame(){
        this.windowManager.gameSettings(this.playerAmount, this.maxLane, this.maxProgress);
        this.windowManager.showMatch();
        this.windowManager.closeGameSettings();
    }

    private JLabel configureLabel(String text)
    {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(font);
        label.setForeground(Color.BLACK);
        return label;
    }

    private JPanel createPlayerRadioPanel(){

        JRadioButton twoPlayer = new JRadioButton("2", true);
        JRadioButton threePlayer = new JRadioButton("3");
        JRadioButton fourPlayer = new JRadioButton("4");

        twoPlayer.setOpaque(false);
        twoPlayer.setForeground(Color.BLACK);
        threePlayer.setOpaque(false);
        threePlayer.setForeground(Color.BLACK);
        fourPlayer.setOpaque(false);
        fourPlayer.setForeground(Color.BLACK);

        twoPlayer.setSelected(true);

        JPanel playerRadioPanel = new JPanel(new GridBagLayout());

        ButtonGroup playerCountGroup = new ButtonGroup();

        GridBagConstraints gbc = new GridBagConstraints();

        twoPlayer.addActionListener(this::playerRadioButtonSelected);
        threePlayer.addActionListener(this::playerRadioButtonSelected);
        fourPlayer.addActionListener(this::playerRadioButtonSelected);

        playerCountGroup.add(twoPlayer);
        playerCountGroup.add(threePlayer);
        playerCountGroup.add(fourPlayer);

        twoPlayer.setFont(font);
        threePlayer.setFont(font);
        fourPlayer.setFont(font);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0,gallery.scaleWidth(20),0,gallery.scaleWidth(20));

        playerRadioPanel.add(twoPlayer,gbc);
        playerRadioPanel.add(threePlayer,gbc);
        playerRadioPanel.add(fourPlayer,gbc);
        playerRadioPanel.setOpaque(false);
        return playerRadioPanel;
    }

    private JPanel createMapRadioPanel(){

        JRadioButton small = new JRadioButton("5X8", true);
        JRadioButton middle = new JRadioButton("6X9");
        JRadioButton big = new JRadioButton("7X20");

        small.setOpaque(false);
        small.setForeground(Color.BLACK);
        middle.setOpaque(false);
        middle.setForeground(Color.BLACK);
        big.setOpaque(false);
        big.setForeground(Color.BLACK);


        JPanel mapRadioPanel = new JPanel(new GridBagLayout());
        mapRadioPanel.setOpaque(false);

        ButtonGroup mapCountGroup = new ButtonGroup();

        GridBagConstraints gbc = new GridBagConstraints();

        small.addActionListener(this::mapRadioButtonSelected);
        middle.addActionListener(this::mapRadioButtonSelected);
        big.addActionListener(this::mapRadioButtonSelected);

        mapCountGroup.add(small);
        mapCountGroup.add(middle);
        mapCountGroup.add(big);

        small.setFont(font);
        middle.setFont(font);
        big.setFont(font);

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0,gallery.scaleWidth(20),0,gallery.scaleWidth(20));

        mapRadioPanel.add(small,gbc);
        mapRadioPanel.add(middle,gbc);
        mapRadioPanel.add(big,gbc);
        return mapRadioPanel;
    }

    private void mapRadioButtonSelected(ActionEvent e){

        Object source = e.getSource();

        if (source instanceof JRadioButton radioButton){
            String radioText = radioButton.getText();
            String[] splitedText = radioText.split("X");

            this.maxLane = Integer.parseInt(splitedText[0]);
            this.maxProgress = Integer.parseInt(splitedText[1]);
        }
    }

    private void playerRadioButtonSelected(ActionEvent e){

        Object source = e.getSource();

        if (source instanceof JRadioButton radioButton){
            this.playerAmount = Integer.parseInt(radioButton.getText());
        }
    }
}
