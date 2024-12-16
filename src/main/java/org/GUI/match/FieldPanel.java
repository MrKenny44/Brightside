package org.GUI.match;

import org.controller.MatchController;
import org.model.Coordinate;
import org.model.entities.Entity;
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

    String marker;
    MatchController controller;


    public FieldPanel(MatchController controller, int lane, int progress, BoardPanel board) {

        this.lane = lane;
        this.progress = progress;
        this.boardPanel = board;
        this.marker = "standard";
        this.controller = controller;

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
            public void mouseEntered(MouseEvent e) {
                marker = "hover";
            }

            @Override
            public void mouseExited(MouseEvent e) {
                marker = "standard";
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
