package org.GUI.menu;
import org.GUI.Gallery;
import org.GUI.windowManager.WindowManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
public class MenuFrame extends JFrame
{
    private static final Gallery gallery = Gallery.galleryInstance();

    private final Font font = gallery.getFont("menuFont");
    private final JPanel buttonPanel = new JPanel(new FlowLayout());
    private final WindowManager windowManager;

    private Integer playerAmount = 2;
    private Integer maxLane = 5;
    private Integer maxProgress = 8;
    private JButton newGame = null;

    public MenuFrame(WindowManager windowManager)
    {
        this.setTitle("Brightside");
        this.setIconImage(Gallery.loadPicture("/icons/Conf.png"));
        this.windowManager = windowManager;
        BufferedImage background = gallery.backgrounds.get(1);

        JPanel menuPanel = new JPanel(){
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(background, 0, 0,this.getWidth(), this.getHeight(), this);
            }
        };

        menuPanel.setLayout(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(2,1));
        inputPanel.setBorder(new EmptyBorder(
                gallery.scaleHeight(500),
                gallery.scaleWidth(0),
                gallery.scaleHeight(100),
                gallery.scaleWidth(0)));

        JPanel playerCountPanel = new JPanel();
        playerCountPanel.setOpaque(false);
        JLabel playerCountLabel = configureLabel("Spieleranzahl");
        playerCountLabel.setHorizontalAlignment(SwingConstants.LEFT);
        JPanel playerRadioPanel = createPlayerRadioPanel();
        playerCountPanel.add(playerCountLabel);
        playerCountPanel.add(playerRadioPanel);

        JPanel mapSizePanel = new JPanel();
        mapSizePanel.setOpaque(false);
        JLabel mapSizeLabel = configureLabel("Kartengröße");
        JPanel mapRadioPanel =  createMapRadioPanel();
        mapSizePanel.add(mapSizeLabel);
        mapSizePanel.add(mapRadioPanel);

        inputPanel.add(playerCountPanel);
        inputPanel.add(mapSizePanel);

        JButton start =  configureButton("Start");
        start.addActionListener(_ -> startGame());

        JButton load = configureButton("Laden");
        load.addActionListener(_ -> loadGame());

        JButton close = configureButton("Beenden");
        close.addActionListener(_ -> System.exit(0));


        inputPanel.setOpaque(false);
        inputPanel.setBackground(new Color(200,200,200,100));
        inputPanel.setPreferredSize(new Dimension(gallery.scaleWidth(600), gallery.scaleHeight(900)));


        buttonPanel.add(start);
        buttonPanel.add(load);
        buttonPanel.add(close);
        buttonPanel.setOpaque(false);
        buttonPanel.setBackground(new Color(200,200,200,150));

        menuPanel.add(inputPanel, BorderLayout.EAST);
        menuPanel.add(buttonPanel, BorderLayout.SOUTH);
        menuPanel.setOpaque(false);
        menuPanel.setForeground(Color.BLACK);

        this.add(menuPanel);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        this.setUndecorated(true);
        this.revalidate();
        this.repaint();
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
        windowManager.closeLoadSlotsDialog();
        if (windowManager.doesMatchExist()){
            windowManager.showMatch();
        }
        else{
            windowManager.showGameSettings();
        }
    }
    private void startNewGame(){
        windowManager.closeLoadSlotsDialog();
        windowManager.closeMatch();
        windowManager.showGameSettings();
        //windowManager.createGame();
    }

    private void loadGame(){
        windowManager.closeGameSettings();
        windowManager.showLoadSlots();
    }

    public void setRunningGame(){
        for (Component component : buttonPanel.getComponents()) {
            if (component instanceof JButton button) {
                if (button.getText().equals("Start") || button.getText().equals("Weiter")) {
                    button.setText("Weiter");
                }
                button.setEnabled(true);
            }
        }
        if(newGame == null){
            newGame = configureButton("Neues Spiel");
            newGame.addActionListener(_ -> startNewGame());
            buttonPanel.add(newGame, BorderLayout.AFTER_LAST_LINE);
        }
    }

    private JButton configureButton(String text){
        int defaultWidth = 400;
        int defaultHeight = 100;

        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(gallery.scaleWidth(defaultWidth), gallery.scaleHeight(defaultHeight)));
        b.setFont(font);
        b.setForeground(Color.BLACK);
        return b;
    }

    private JLabel configureLabel(String text)
    {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(font);
        label.setForeground(Color.BLACK);
        return label;
    }

}