package org.GUI;

import org.tiles.TileSheet;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class CardsPanel extends JPanel implements MouseListener
{

    TileSheet cardSheet;
    Map<String, BufferedImage> cardsAtlas;
    String[] playerHand;

    public CardsPanel()
    {
        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        this.setBackground(new Color(124, 95, 67));
        //this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        //this.setOpaque(false);

        this.addMouseListener(this);

        cardSheet = new TileSheet("/cards/cards.png" , 162, 302);
        cardsAtlas = initCardImages();

        playerHand = new String[] {"broadside_left", "broadside_right", "ram", "maneuver", "hook", "steer", "lay_mines", "1_forward", "2_forward" };

    }

    Map<String, BufferedImage> initCardImages() {
        Map<String, BufferedImage> cardImages = new HashMap<>();
        cardImages.put("broadside_left", cardSheet.getTile(0, 0));
        cardImages.put("broadside_right", cardSheet.getTile(1, 0));
        cardImages.put("ram", cardSheet.getTile(2, 0));
        cardImages.put("maneuver", cardSheet.getTile(3, 0));
        cardImages.put("hook", cardSheet.getTile(4, 0));
        cardImages.put("steer", cardSheet.getTile(5, 0));
        cardImages.put("lay_mines", cardSheet.getTile(6, 0));
        cardImages.put("1_forward", cardSheet.getTile(7, 0));
        cardImages.put("2_forward", cardSheet.getTile(8, 0));
        return cardImages;
    }

    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        int currentWidth = getWidth();
        int currentHeight = getHeight();

        double scaleX = currentWidth / (double) 560;
        double scaleY = currentHeight / (double) 325;
        double scale = Math.min(scaleX, scaleY);

        int newWidth = (int) (560 * scale);
        int newHeight = (int) (325 * scale);

        int offsetX = (currentWidth - newWidth) / 2;
        int offsetY = (currentHeight - newHeight) / 2;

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
                g.drawImage(cardsAtlas.get(playerHand[x]), (x-6)*90 + 13, y*160 + 7,81,151, null);
            } else {
                g.drawImage(cardsAtlas.get(playerHand[x]), x*90 + 13, y*160 + 7,81,151, null);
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
