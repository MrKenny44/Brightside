package org.GUI.match;

import org.GUI.Gallery;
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
    public int currentWaveTile;
    public int currentRockTile;
    public Gallery gallery;

    private MatchController controller;

    int boardwidth, boardheight;
    List<FieldPanel> fields;
    Timer tileChangeTimer;

    final int TILE_SIZE = 48;


    public BoardPanel(MatchController controller, int boardWidth, int boardHeight) {

        this.controller = controller;
        this.boardwidth = boardWidth;
        this.boardheight = boardHeight;

        this.setLayout(new GridLayout(boardHeight, boardWidth));
        this.setBorder(new LineBorder(Color.WHITE));
        this.setOpaque(false);

        gallery = new Gallery();

        fields = initFields();

        currentWaveTile = 0;
        currentRockTile = 0;
        tileChangeTimer = new Timer(200, (ActionEvent e) -> updateTile());
        tileChangeTimer.start();
    }

    private void updateTile() {
        currentWaveTile = (currentWaveTile + 1) % (Gallery.wavesCount -1);
        currentRockTile = (currentRockTile + 1) % (Gallery.rockCount -1);
        repaint();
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
}
