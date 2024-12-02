package org.GUI.setup;


import org.GUI.match.MatchPanel;
import org.GUI.match.GUI;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionEvent;

public class MenuePanel extends JPanel
{
    Integer playerCount = null;
    Integer maxLane = null;
    Integer maxProgess = null;

    GUI frame;

    Font font = new Font("Dialog", Font.BOLD, 50);

    public MenuePanel(GUI frame)
    {       
        this.frame = frame;
        this.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(4,1));
        JPanel buttonPanel = new JPanel(new BorderLayout());


        inputPanel.setPreferredSize(new Dimension(400,400));
        inputPanel.setMaximumSize(new Dimension(500,400));

        JLabel playerCountLabel = new JLabel("Spieler Anzahl:", JLabel.CENTER);
        playerCountLabel.setFont(font);


        JLabel mapSizeLabel = new JLabel("Kartengröße:", JLabel.CENTER);
        mapSizeLabel.setFont(font);

        JButton start = new JButton("Start");
        start.setPreferredSize(new Dimension(400,200));
        start.setFont(font);
        start.addActionListener(e -> startGame());

        JButton close = new JButton("Beenden");
        close.setPreferredSize(new Dimension(400,200));
        close.setFont(font);
        close.addActionListener(e -> System.exit(0));

        inputPanel.add(playerCountLabel);
        inputPanel.add(createPlayerRadioPanel());
        inputPanel.add(mapSizeLabel);
        inputPanel.add(createMapRadioPanel());


        buttonPanel.add(start, BorderLayout.EAST);
        buttonPanel.add(close, BorderLayout.WEST);

        this.add(inputPanel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createPlayerRadioPanel(){

        JRadioButton twoPlayer = new JRadioButton("2", true);
        JRadioButton threePlayer = new JRadioButton("3");
        JRadioButton fourPlayer = new JRadioButton("4");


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
        gbc.insets = new Insets(0,50,0,50);

        playerRadioPanel.add(twoPlayer,gbc);
        playerRadioPanel.add(threePlayer,gbc);
        playerRadioPanel.add(fourPlayer,gbc);

        return playerRadioPanel;
    }

    private JPanel createMapRadioPanel(){

        JRadioButton small = new JRadioButton("5X8", true);
        JRadioButton middle = new JRadioButton("6X9");
        JRadioButton big = new JRadioButton("7X10");

        JPanel mapRadioPanel = new JPanel(new GridBagLayout());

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
        gbc.insets = new Insets(0,50,0,50);

        mapRadioPanel.add(small,gbc);
        mapRadioPanel.add(middle,gbc);
        mapRadioPanel.add(big,gbc);

        return mapRadioPanel;
    }

    private void playerRadioButtonSelected(ActionEvent e){

        Object source = e.getSource();

        if (source instanceof JRadioButton){
            JRadioButton radioButton = (JRadioButton) source; 

            this.playerCount = Integer.parseInt(radioButton.getText());
        }   
    }

    private void mapRadioButtonSelected(ActionEvent e){

        Object source = e.getSource();

        if (source instanceof JRadioButton){
            JRadioButton radioButton = (JRadioButton) source;

            String radioText = radioButton.getText();
            String[] splitedText = radioText.split("X");

            this.maxLane = Integer.parseInt(splitedText[0]);
            this.maxProgess = Integer.parseInt(splitedText[1]);
        }   
    }

    private void startGame()
    {
        int boardWidth = 22;    // 12, 18, 22W
        int boardHeight = 6;    // 4, 5, 6
        final int windowWidth = Math.min(1200, Toolkit.getDefaultToolkit().getScreenSize().width);
        final int windowHeight = Math.min(800, Toolkit.getDefaultToolkit().getScreenSize().height);;

        JFrame gameUI = new JFrame();
        gameUI.setPreferredSize(new Dimension(windowWidth, windowHeight));
        gameUI.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        MatchPanel matchPanel = new MatchPanel(boardWidth,boardHeight, windowWidth, windowHeight);
        gameUI.add(matchPanel);
        gameUI.pack();
        gameUI.setVisible(true);

        frame.setVisible(false);
    }
}