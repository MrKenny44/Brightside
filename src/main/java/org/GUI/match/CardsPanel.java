package org.GUI.match;

import org.tiles.TileSheet;
import org.model.cards.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class CardsPanel extends JPanel implements MouseListener
{

    TileSheet cardSheet;
    Map<String, BufferedImage> cardsAtlas;
    Card[] playerHand;

    boolean init = true;
    int baseWidth;
    int baseHeight;

    public CardsPanel()
    {
        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        //this.setBackground(new Color(124, 95, 67));
        this.setPreferredSize(new Dimension(800, 300));
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.setOpaque(false);

        this.addMouseListener(this);

        cardSheet = new TileSheet("/cards/cards.png" , 162, 302);
        cardsAtlas = initCardImages();

        playerHand = new Card[]{new BroadsideLeft(), new BroadsideRight(), new Ram(), new Maneuver(), new Hook(), new Steer(), new LayMines(), new ForwardOne(), new ForwardTwo(), new Ram(), new LayMines(), new ForwardOne()};

    }

    Map<String, BufferedImage> initCardImages() {
        Map<String, BufferedImage> cardImages = new HashMap<>();
        cardImages.put(Card.broadsideLeft, cardSheet.getTile(0, 0));
        cardImages.put(Card.broadsideRight, cardSheet.getTile(1, 0));
        cardImages.put(Card.ram, cardSheet.getTile(2, 0));
        cardImages.put(Card.maneuver, cardSheet.getTile(3, 0));
        cardImages.put(Card.hook, cardSheet.getTile(4, 0));
        cardImages.put(Card.steer, cardSheet.getTile(5, 0));
        cardImages.put(Card.layMines, cardSheet.getTile(6, 0));
        cardImages.put(Card.forwardOne, cardSheet.getTile(7, 0));
        cardImages.put(Card.forwardTwo, cardSheet.getTile(8, 0));
        return cardImages;
    }

    public void paintComponent(Graphics g)
    {
        if(init) {
            baseWidth = this.getWidth();
            baseHeight = this.getHeight();
            init = false;
        }

        super.paintComponent(g);

        int currentWidth = getWidth();
        int currentHeight = getHeight();

        double scaleX = currentWidth / (double) baseWidth;
        double scaleY = currentHeight / (double) baseHeight;
        double scale = Math.min(scaleX, scaleY);

        int newWidth = (int) (baseWidth * scale);
        int newHeight = (int) (baseHeight * scale);

        int offsetX = (currentWidth - newWidth) / 2;
        int offsetY = (currentHeight - newHeight) / 2;

        //offsetX = 0;
        //offsetY = 0;

        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(offsetX, offsetY);
        g2d.scale(scale, scale);


        drawCards(g2d);
    }

    public void drawCards(Graphics2D g)
    {
        int y = 0;
        for(int x = 0; x < playerHand.length; x++) {
            if(x > 5) {
                y = 1;
                g.drawImage(cardsAtlas.get(playerHand[x].identifier()), (x-6)*90 + 13, y*160 + 7,81,151, null);
            } else {
                g.drawImage(cardsAtlas.get(playerHand[x].identifier()), x*90 + 13, y*160 + 7,81,151, null);
            }

        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        System.out.println(e.getX() + " " + e.getY());
    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }


}
