package org.GUI.match;

import org.GUI.Gallery;
import org.controller.MatchController;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel {
    public int currentWaveTile;
    public int currentRockTile;


    private final MatchController controller;

    int currentLoop = 0;
    int boardWidth, boardHeight;
    List<FieldPanel> fields;
    Gallery gallery;

    final int TILE_SIZE = 64;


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
    }

    private void updateTile() {
        if (currentLoop >= 0){
            currentWaveTile = (currentWaveTile + 1) % (Gallery.wavesCount -1);
            currentRockTile = (currentRockTile + 1) % (Gallery.rockCount -1);
            currentLoop = 0;
        }
        currentLoop ++;
        repaint();
        revalidate();
    }

    private List<FieldPanel> initFields() {
        List<FieldPanel> fields = new ArrayList<>();
        for(int lane = 1; lane <= boardHeight; lane++) {
            for(int progress = 1; progress <= boardWidth; progress++) {
                FieldPanel field = new FieldPanel(controller, lane,progress,this);
                this.add(field);
                fields.add(field);
            }
        }
        return fields;
    }

    public void updateBoard(){
        updateTile();
        for(Component fp: this.getComponents())
        {
            ((FieldPanel) fp).updateField();
        }
        repaint();
        revalidate();
    }
}
