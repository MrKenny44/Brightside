package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;
import org.model.Coordinate;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel {
    public int currentWaveTile;
    public int currentRockTile;

    private final MatchController controller;

    int boardWidth, boardHeight;
    List<FieldPanel> fields;
    Timer tileChangeTimer;
    Gallery gallery;

    final int TILE_SIZE = 48;


    public BoardPanel(MatchController controller, Gallery gallery, int boardWidth, int boardHeight) {

        this.controller = controller;
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        this.gallery = gallery;

        this.setLayout(new GridLayout(boardHeight, boardWidth));
        this.setBorder(new LineBorder(Color.WHITE));
        this.setOpaque(false);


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
        for(int lane = 1; lane <= boardHeight; lane++) {
            for(int progress = 1; progress <= boardWidth; progress++) {
                FieldPanel field = new FieldPanel(lane,progress,this, controller.getBoard().get(new Coordinate(lane, progress)));
                this.add(field);
                fields.add(field);
            }
        }
        return fields;
    }
}
