package org.GUI.menu;

import org.GUI.Gallery;
import org.GUI.windowManager.WindowManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class SettingPanel extends JPanel
{
    private static final Gallery gallery = Gallery.galleryInstance();
    private static final Font font = gallery.getFont("menuFont");
    private final WindowManager windowManager;
    private Integer playerAmount = 2;
    private Integer maxLane = 5;
    private Integer maxProgress = 8;

    public SettingPanel(WindowManager windowManager)
    {
        this.windowManager = windowManager;
        setup();
    }

    private void setup() {
        this.setLayout(new BorderLayout());
        this.setOpaque(false);
        setupButtonPanel();
        setupInputPanel();
    }

    private void setupButtonPanel()
    {
        JPanel buttonPanel = new JPanel();
        JButton startGame =  MenuFrame.configureButton("Spiel starten");
        startGame.addActionListener(_ -> startGame());

        JButton goBack = MenuFrame.configureButton("Zurück");
        goBack.addActionListener(_ -> goBack());

        buttonPanel.add(startGame);
        buttonPanel.add(goBack);
        buttonPanel.setOpaque(true);
        buttonPanel.setBackground(new Color(200,200,200,150));

        this.add(buttonPanel, BorderLayout.SOUTH);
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

    private void setupInputPanel(){
        JPanel inputPanel = new JPanel(new GridLayout(3,1));
        inputPanel.setBorder(new EmptyBorder(
                gallery.scaleHeight(500),
                gallery.scaleWidth(0),
                gallery.scaleHeight(100),
                gallery.scaleWidth(0)));

        JPanel playerCountPanel = new JPanel();
        playerCountPanel.setOpaque(true);
        JLabel playerCountLabel = MenuFrame.configureLabel("Spieleranzahl");
        playerCountLabel.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel playerRadioPanel = createPlayerRadioPanel();
        playerCountPanel.add(playerCountLabel);
        playerCountPanel.add(playerRadioPanel);

        JPanel mapSizePanel = new JPanel();
        mapSizePanel.setOpaque(true);
        JLabel mapSizeLabel = MenuFrame.configureLabel("Kartengröße");
        JPanel mapRadioPanel =  createMapRadioPanel();
        mapSizePanel.add(mapSizeLabel);
        mapSizePanel.add(mapRadioPanel);

        JPanel rockSpawnPanel = new JPanel();
        rockSpawnPanel.setOpaque(true);
        JLabel rockSpawnLabel = MenuFrame.configureLabel("Rock Spawner");
        rockSpawnLabel.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel rockRadioPanel = createPlayerRadioPanel();
        rockSpawnPanel.add(rockSpawnLabel);
        rockSpawnPanel.add(rockRadioPanel);

        inputPanel.add(playerCountPanel);
        inputPanel.add(mapSizePanel);
        inputPanel.add(rockSpawnPanel);

        inputPanel.setOpaque(false);
        inputPanel.setBackground(new Color(200,200,200,100));
        inputPanel.setPreferredSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(900)));

        this.add(inputPanel, BorderLayout.CENTER);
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

    private void playerRadioButtonSelected(ActionEvent e){

        Object source = e.getSource();

        if (source instanceof JRadioButton radioButton){
            this.playerAmount = Integer.parseInt(radioButton.getText());
        }
    }

    public void startGame(){
        this.windowManager.gameSettings(this.playerAmount, this.maxLane, this.maxProgress);
        this.windowManager.showMatch();
        this.windowManager.closeGameSettings();
    }

    public void goBack(){
        this.windowManager.showMenue();
    }

}
