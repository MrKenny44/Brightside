package org.GUI.match;

import org.controller.MatchController;
import org.model.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class FieldPanel extends JPanel {

    private BufferedImage imgEntity = null;
    //private Entity entity = null;

    BoardPanel boardPanel;

    int lane;
    int progress;


    BufferedImage markerImage;
    MatchController controller;
    boolean shipOfCurrentPlayer = false;


    public FieldPanel(MatchController controller, int lane, int progress, BoardPanel board) {

        this.lane = lane;
        this.progress = progress;
        this.boardPanel = board;
        this.controller = controller;
        this.markerImage = boardPanel.gallery.markerAtlas.get(0);

        updateField();
        //this.setBorder(BorderFactory.createLineBorder(Color.black));
        this.setPreferredSize(new Dimension(board.TILE_SIZE, board.TILE_SIZE));
        this.setOpaque(false);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                System.out.println(progress + "," + lane);
                controller.setTarget(new Coordinate(lane, progress));
            }

            @Override
            public void mouseEntered(MouseEvent e)
            {
                markerImage = boardPanel.gallery.markerAtlas.get(1);
                repaint();
            }


            @Override
            public void mouseExited(MouseEvent e)
            {
                markerImage = boardPanel.gallery.markerAtlas.get(0);
                repaint();
            }
        });
    }


    public void updateField()
    {
        this.imgEntity = getEntityImg(controller.getBoard().get(new Coordinate(lane, progress)));
    }

    private BufferedImage getEntityImg (Entity entity){
        if (entity instanceof Ship ship){
            int player = ship.playerID();
            shipOfCurrentPlayer =(player == controller.getCurrentPlayer().getPlayerID());
            return boardPanel.gallery.shipAtlas.get(player);

        }
        else if (entity instanceof Rock){
            return boardPanel.gallery.rockAtlas.get(boardPanel.currentRockTile);
        }
        else if (entity instanceof Mine){
            return boardPanel.gallery.mineAtlas.get(0);
        }


        return null;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(boardPanel.gallery.waveAtlas.get(boardPanel.currentWaveTile),
                0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);

        g.drawImage(markerImage,0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);

        if (this.imgEntity != null){
            g.drawImage(this.imgEntity, 0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);
            if(shipOfCurrentPlayer)
            {
                g.drawImage(boardPanel.gallery.shipHighlight, 0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);
            }
        }
        //g.drawImage(boardPanel.markerAtlas.get(marker), 2,2,boardPanel.TILE_SIZE-4, boardPanel.TILE_SIZE-4, null);
    }
}
