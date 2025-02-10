package org.GUI.match;

import org.GUI.Gallery;
import org.GUI.scoreboard.Scoreboard;
import org.GUI.windowManager.WindowManager;
import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.matchConfig.Player;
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
    Scoreboard scoreboard;

    Timer tileChangeTimer;

    public MatchPanel(MatchController controller ,WindowManager windowManager, int boardWidth, int boardHeight)
    {
        this.controller = controller;
        this.windowManager = windowManager;

        gallery = new Gallery();


        navPanel = new NavigationPanel(this);
        boardPanel = new BoardPanel(this, boardWidth, boardHeight);
        southPanel = new SouthPanel(this);

        this.setLayout(new BorderLayout());
        background = new BufferedImage(1200, 800, BufferedImage.TYPE_INT_ARGB);
        getTextures();

        //east und west erstmal Platzhalter für richtige Panel
        //JButton east = new JButton("East");
        //east.setPreferredSize(new Dimension(200, 0));

        scoreboard = new Scoreboard(controller, gallery);
        scoreboard.setPreferredSize(new Dimension(300,100));


        //JButton west = new JButton("West");
        //west.setPreferredSize(new Dimension(100, 0));



        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS)); // Vertikale Anordnung
        centerContainer.setOpaque(false);

        /*
        Wrapper Panel hält BoardPanel, damit die Größe vom Board nicht über den gesamten
        Bildschirm gestretched wird.
         */
        JPanel wrapperPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        //centerContainer.setPreferredSize(new Dimension(boardWidth*boardPanel.TILE_SIZE, boardHeight*boardPanel.TILE_SIZE));
        wrapperPanel.setOpaque(false);
        wrapperPanel.add(boardPanel);

        centerContainer.add(Box.createVerticalGlue()); // Oben Platzhalter für Zentrierung
        centerContainer.add(wrapperPanel);             // GridPanel einfügen
        centerContainer.add(Box.createVerticalGlue()); // Unten Platzhalter für Zentrierung

        this.add(navPanel, BorderLayout.NORTH);
        this.add(centerContainer, BorderLayout.CENTER);
        this.add(southPanel, BorderLayout.SOUTH);
        this.add(scoreboard, BorderLayout.EAST);
        //this.add(west, BorderLayout.WEST);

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
        scoreboard.update();
    }

}
