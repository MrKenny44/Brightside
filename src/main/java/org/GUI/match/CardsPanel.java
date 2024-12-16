package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;
import org.model.cards.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;

public class CardsPanel extends JPanel implements MouseListener
{
    List<Card> playerHand;

    MatchController controller;

    boolean init = true;
    int baseWidth;
    int baseHeight;
    Gallery gallery;

    public CardsPanel(Gallery gallery, MatchController controller)
    {
        this.controller = controller;
        this.gallery = gallery;
        this.setLayout(new FlowLayout(FlowLayout.CENTER));
        //this.setBackground(new Color(124, 95, 67));
        this.setPreferredSize(new Dimension(800, 300));
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.setOpaque(false);

        this.addMouseListener(this);

        playerHand = controller.getCurrentHand(); //new Card[]{new BroadsideLeft(), new BroadsideRight(), new Ram(), new Maneuver(), new Hook(), new Steer(), new LayMines(), new ForwardOne(), new ForwardTwo(), new Ram(), new LayMines(), new ForwardOne()};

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
        for(int x = 0; x < playerHand.size(); x++) {
            if(x > 5) {
                y = 1;
                g.drawImage(gallery.cards.get(playerHand.get(x).identifier()), (x-6)*90 + 13, y*160 + 7,81,151, null);
            } else {
                g.drawImage(gallery.cards.get(playerHand.get(x).identifier()), x*90 + 13, y*160 + 7,81,151, null);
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
