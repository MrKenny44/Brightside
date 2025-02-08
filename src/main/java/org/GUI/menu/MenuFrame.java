package org.GUI.menu;

import org.GUI.Gallery;
import org.GUI.windowManager.WindowManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;

public class MenuFrame extends JFrame
{
    Integer playerAmount = 2;
    Integer maxLane = 5;
    Integer maxProgress = 8;

    WindowManager windowManager;

    Font font = new Font("Dialog", Font.BOLD, 50);

    ArrayList<JComponent> components = new ArrayList<>();

    JPanel buttonPanel = new JPanel(new BorderLayout());

    public MenuFrame(WindowManager windowManager)
    {
        this.setTitle("Brightside");
        this.setIconImage(Gallery.loadPicture(new File("src/main/resources/icons/Conf.png")));
        this.windowManager = windowManager;
        this.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(4,1));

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

        JButton load = new JButton("Laden");
        load.setPreferredSize(new Dimension(400,200));
        load.setFont(font);
        load.addActionListener(e -> loadGame());

        JButton close = new JButton("Beenden");
        close.setPreferredSize(new Dimension(400,200));
        close.setFont(font);
        close.addActionListener(e -> System.exit(0));

        inputPanel.add(playerCountLabel);
        JPanel playerRadioPanel = createPlayerRadioPanel();
        inputPanel.add(playerRadioPanel);
        inputPanel.add(mapSizeLabel);
        JPanel mapRadioPanel =  createMapRadioPanel();
        inputPanel.add(mapRadioPanel);


        buttonPanel.add(start, BorderLayout.EAST);
        buttonPanel.add(load, BorderLayout.CENTER);
        buttonPanel.add(close, BorderLayout.WEST);

        this.add(inputPanel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);


        components.add(start);
        components.add(close);


    }

    private JPanel createPlayerRadioPanel(){

        JRadioButton twoPlayer = new JRadioButton("2", true);
        JRadioButton threePlayer = new JRadioButton("3");
        JRadioButton fourPlayer = new JRadioButton("4");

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
        gbc.insets = new Insets(0,50,0,50);

        playerRadioPanel.add(twoPlayer,gbc);
        playerRadioPanel.add(threePlayer,gbc);
        playerRadioPanel.add(fourPlayer,gbc);

        components.add(twoPlayer);
        components.add(threePlayer);
        components.add(fourPlayer);

        return playerRadioPanel;
    }

    private JPanel createMapRadioPanel(){

        JRadioButton small = new JRadioButton("5X8", true);
        JRadioButton middle = new JRadioButton("6X9");
        JRadioButton big = new JRadioButton("7X20");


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

        components.add(small);
        components.add(middle);
        components.add(big);

        return mapRadioPanel;
    }

    private void playerRadioButtonSelected(ActionEvent e){

        Object source = e.getSource();

        if (source instanceof JRadioButton radioButton){
            this.playerAmount = Integer.parseInt(radioButton.getText());
        }   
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

    private void startGame()
    {
        windowManager.gameSettings(this.playerAmount, this.maxLane, this.maxProgress);
        windowManager.showMatch();
    }
    private void startNewGame(){
        windowManager.gameSettings(this.playerAmount, this.maxLane, this.maxProgress);
        windowManager.createGame();
    }

    private void loadGame(){
        windowManager.showLoadSlots();
    }

    public void setRunningGame(){
        for (Component component : components) {
            if (component instanceof JButton button) {
                if (button.getText().equals("Start") || button.getText().equals("Weiter")) {
                    button.setText("Weiter");
                }
                button.setEnabled(true);
            }
        }

        JButton newGame = new JButton("Neues Spiel");
        newGame.setPreferredSize(new Dimension(400,200));
        newGame.setFont(font);
        newGame.addActionListener(e -> startNewGame());

        buttonPanel.add(newGame, BorderLayout.AFTER_LAST_LINE);


    }
}