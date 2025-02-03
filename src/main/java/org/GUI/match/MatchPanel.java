package org.GUI.match;

import org.GUI.Gallery;
import org.GUI.windowManager.WindowManager;
import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.Player;
import org.model.cards.Card;
import org.model.entities.Entity;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Objects;
import java.util.List;

public class MatchPanel extends JPanel
{
    private final MatchController controller;
    public WindowManager windowManager;
    public Gallery gallery;

    BufferedImage background;
    NavigationPanel navPanel;
    BoardPanel boardPanel;
    SouthPanel southPanel;


    Timer tileChangeTimer;
    /*
     * TODO: https://docs.oracle.com/javase/tutorial/uiswing/layout/gridbag.html
     */

    public MatchPanel(MatchController controller ,WindowManager windowManager, int boardWidth, int boardHeight)
    {
        this.controller = controller;
        this.windowManager = windowManager;

        gallery = new Gallery();


        navPanel = new NavigationPanel(this);
        boardPanel = new BoardPanel(this, boardWidth, boardHeight);
        southPanel = new SouthPanel(this);

        this.setLayout(new GridBagLayout());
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

        tileChangeTimer = new Timer(500, (ActionEvent e) -> this.updateBoardAnimation());
        tileChangeTimer.start();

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

    public Player getCurrentPlayer(){
       return this.controller.getCurrentPlayer();
    }

    public List<Coordinate> getPossibleTargets(){
        return this.controller.getPossibleTargets();
    }

    public HashMap<Coordinate, Entity> getBoard(){
        return this.controller.getBoard();
    }

    public List<Card> getCurrentHand(){
        return this.controller.getCurrentHand();
    }

    public void chooseCard(Card card){
        this.controller.chooseCard(card);
        this.updateAll();
    }

    public void setTarget (Coordinate target) {
        controller.setTarget(target);
        this.updateAll();
    }

    public void resetTurn(){
        this.controller.resetTurn();
        this.updateAll();
    }

    public void endTurn(){
        this.controller.endTurn();
        this.updateAll();
    }

    public void updateBoardAnimation(){
        boardPanel.updateBoardAnimation();
    }

    public void updateAll()
    {
        boardPanel.updateBoard();
        southPanel.updateSouthPanel();
    }

}
