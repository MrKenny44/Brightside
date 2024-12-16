package org.GUI.match;

import org.controller.MatchController;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class FieldPanel extends JPanel {

    private BufferedImage imgEntity = null;
    //private Entity entity = null;

    BoardPanel boardPanel;

    int lane;
    int progress;

    String marker;


    public FieldPanel(int lane, int progress, BoardPanel board, Entity entity) {

        this.lane = lane;
        this.progress = progress;
        this.boardPanel = board;
        this.marker = "standard";

        this.imgEntity = getEntityImg(entity);

        //this.setBorder(BorderFactory.createLineBorder(Color.black));
        this.setPreferredSize(new Dimension(board.TILE_SIZE, board.TILE_SIZE));
        this.setOpaque(false);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                System.out.println(e.getX() + "," + e.getY());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                marker = "hover";
            }

            @Override
            public void mouseExited(MouseEvent e) {
                marker = "standard";
            }

        });

    }

    private BufferedImage getEntityImg (Entity entity){
        if (entity instanceof Ship ship){
            int player = ship.playerID();
            return boardPanel.gallery.shipAtlas.get(player);

        }
        else if (entity instanceof Rock){
            return boardPanel.gallery.rockAtlas.get(boardPanel.currentRockTile);
        }

        return null;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(boardPanel.gallery.waveAtlas.get(boardPanel.currentWaveTile),
                0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);

        if (this.imgEntity != null){
            g.drawImage(this.imgEntity, 0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);
        }
        //g.drawImage(boardPanel.markerAtlas.get(marker), 2,2,boardPanel.TILE_SIZE-4, boardPanel.TILE_SIZE-4, null);
    }
}
