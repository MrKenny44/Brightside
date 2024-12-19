package org.GUI.match;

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
import java.util.List;

public class FieldPanel extends JPanel {

    private BufferedImage imgEntity = null;
    //private Entity entity = null;

    BoardPanel boardPanel;

    int lane;
    int progress;


    BufferedImage markerImage;
    boolean shipOfCurrentPlayer = false;
    MatchPanel matchPanel;


    public FieldPanel(MatchPanel matchPanel, int lane, int progress, BoardPanel board) {

        this.matchPanel = matchPanel;
        this.lane = lane;
        this.progress = progress;
        this.boardPanel = board;

        this.markerImage = matchPanel.gallery.markerAtlas.get(0);

        updateField();
        //this.setBorder(BorderFactory.createLineBorder(Color.black));
        this.setPreferredSize(new Dimension(board.TILE_SIZE, board.TILE_SIZE));
        this.setOpaque(false);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                super.mousePressed(e);
                System.out.println(progress + "," + lane);
                matchPanel.controller.setTarget(new Coordinate(lane, progress));
                matchPanel.updateAll();
            }

            @Override
            public void mouseEntered(MouseEvent e)
            {
                markerImage = matchPanel.gallery.markerAtlas.get(1);
                repaint();
            }


            @Override
            public void mouseExited(MouseEvent e)
            {
                markerImage = matchPanel.gallery.markerAtlas.get(0);
                repaint();
            }
        });
    }


    public void updateField()
    {
        Coordinate c = new Coordinate(lane, progress);
        this.imgEntity = getEntityImg(matchPanel.controller.getBoard().get(c));

        List<Coordinate> possibleTargets = matchPanel.controller.getPossibleTargets();
        if(possibleTargets != null){
            if (possibleTargets.contains(c))
            {
                markerImage = matchPanel.gallery.markerAtlas.get(2);
            }else
            {
                markerImage = matchPanel.gallery.markerAtlas.get(0);
            }
        }
    }

    private BufferedImage getEntityImg (Entity entity){
        if (entity instanceof Ship ship){
            int player = ship.playerID();
            shipOfCurrentPlayer =(player == matchPanel.controller.getCurrentPlayer().getPlayerID());
            return matchPanel.gallery.shipAtlas.get(player);

        }
        else if (entity instanceof Rock){
            return matchPanel.gallery.rockAtlas.get(boardPanel.currentRockTile);
        }
        else if (entity instanceof Mine){
            return matchPanel.gallery.mineAtlas.get(0);
        }


        return null;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(matchPanel.gallery.waveAtlas.get(boardPanel.currentWaveTile),
                0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);

        g.drawImage(markerImage,0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);

        if (this.imgEntity != null){
            if(shipOfCurrentPlayer)
            {
                g.drawImage(matchPanel.gallery.shipHighlight, 0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);
            }
            g.drawImage(this.imgEntity, 0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);
        }
    }
}
