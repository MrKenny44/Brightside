package org.GUI.match;

import org.controller.MatchController;
import org.model.Coordinate;
import org.tiles.TileSheet;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class BoardPanel extends JPanel {

    private MatchController controller;

    int boardwidth, boardheight;
    TileSheet waves;
    Map<Integer, BufferedImage> wavesAtlas;
    List<FieldPanel> fields;

    TileSheet fieldmarker;
    Map<String, BufferedImage> markerAtlas;

    int currentWaveTile;
    Timer tileChangeTimer;

    final int TILE_SIZE = 48;

    public BoardPanel(MatchController controller, int boardWidth, int boardHeight) {

        this.controller = controller;

        System.out.println(controller.getBoard());

        this.boardwidth = boardWidth;
        this.boardheight = boardHeight;

        this.setLayout(new GridLayout(boardHeight, boardWidth));
        this.setBorder(new LineBorder(Color.WHITE));
        this.setOpaque(false);

        waves = new TileSheet("/waves/waves.png",32,32);
        wavesAtlas = initWaves();

        fieldmarker = new TileSheet("/marker/fieldmarker.png",59,59);
        markerAtlas = initMarker();

        fields = initFields();

        currentWaveTile = 0;
        tileChangeTimer = new Timer(200, (ActionEvent e) -> updateTile());
        tileChangeTimer.start();

    }

    private void updateTile() {
        currentWaveTile = (currentWaveTile + 1) % 5;
        repaint();
    }

    private Map<Integer, BufferedImage> initWaves() {
        Map<Integer, BufferedImage> wavesAtlas = new HashMap<>();
        wavesAtlas.put(0,waves.getTile(0,0));
        wavesAtlas.put(1,waves.getTile(1,0));
        wavesAtlas.put(2,waves.getTile(2,0));
        wavesAtlas.put(3,waves.getTile(3,0));
        wavesAtlas.put(4,waves.getTile(4,0));
        return wavesAtlas;
    }

    private List<FieldPanel> initFields() {
        List<FieldPanel> fields = new ArrayList<>();
        for(int lane = 1; lane <= boardheight; lane++) {
            for(int progress = 1; progress <= boardwidth; progress++) {
                FieldPanel field = new FieldPanel(lane,progress,this, controller.getBoard().get(new Coordinate(lane, progress)));
                this.add(field);
                fields.add(field);
            }
        }
        return fields;
    }

    private Map<String, BufferedImage> initMarker() {
        Map<String, BufferedImage> markerAtlas = new HashMap<>();
        markerAtlas.put("standard", fieldmarker.getTile(0,0));
        markerAtlas.put("hover", fieldmarker.getTile(1,0));
        return markerAtlas;
    }



}
