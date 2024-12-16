package org.GUI.match;

import org.GUI.windowManager.WindowManager;
import org.controller.MatchController;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;


public class MatchPanel extends JPanel
{
    private MatchController controller;

    BufferedImage background;
    private BufferedImage scaledImage;

    int windowWidth, windowHeight;
    NavigationPanel navPanel;
    CardsPanel cardsPanel;
    BoardPanel boardPanel;
    SouthPanel southPanel;

    WindowManager windowManager = null;
    /**
     * TODO: https://docs.oracle.com/javase/tutorial/uiswing/layout/gridbag.html
     */

    public MatchPanel(MatchController controller ,WindowManager windowManager, int boardWidth, int boardHeight, int windowWidth, int windowHeight)
    {
        this.controller = controller;

        this.windowManager = windowManager;

        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;


        navPanel = new NavigationPanel(this.windowManager);
        //cardsPanel = new CardsPanel();
        boardPanel = new BoardPanel(controller,boardWidth, boardHeight);
        southPanel = new SouthPanel();

        this.setLayout(new GridBagLayout());
        //this.setBackground(new Color(12, 86, 136));
        //this.setBackground(new Color(145, 111, 86));


        background = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_ARGB);
        getTextures();

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.WEST;
        this.add(navPanel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        gbc.gridheight = 3;
        gbc.weightx = 0.5;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(boardPanel, gbc);
/*
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        gbc.gridheight = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(new JButton(), gbc);
*/
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        gbc.gridheight = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10,10,10,10);
        gbc.anchor = GridBagConstraints.CENTER;
        this.add(southPanel, gbc);

        /*gbc.gridx = 3;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.weightx = 1;
        gbc.weighty = 1;
        this.add(new JButton(), gbc);*/


    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(background, 0, 0, getWidth(), getHeight(), this);

    }

    private void getTextures() {
       try {
           background = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/backgrounds/matchbackground.jpg")));
       } catch (IOException e) {
           throw new RuntimeException(e);
       }

    }

}
