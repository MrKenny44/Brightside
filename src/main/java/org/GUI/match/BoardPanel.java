package org.GUI.match;

import org.GUI.Gallery;
import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel {
    int currentWaveTile;
    int currentRockTile;


    private int currentLoop = 0;
    private final int boardWidth, boardHeight;
    private final MatchPanel matchPanel;

    final int TILE_SIZE = 48;


    public BoardPanel(MatchPanel matchPanel, int boardWidth, int boardHeight) {
        this.matchPanel = matchPanel;
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;


        this.setLayout(new GridLayout(boardHeight, boardWidth));
        this.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(10,0,10,0,Color.BLUE),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(boardWidth*TILE_SIZE, boardHeight*TILE_SIZE));
        this.setBounds(0, 0, boardWidth*TILE_SIZE, boardHeight*TILE_SIZE);


        List<FieldPanel> fields = initFields();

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
                FieldPanel field = new FieldPanel(matchPanel, lane,progress,this);
                this.add(field);
                fields.add(field);
            }
        }
        return fields;
    }

    public void updateBoardAnimation(){
        updateTile();
    }

    public void updateBoard(){
        for(Component fp: this.getComponents())
        {
            ((FieldPanel) fp).updateField();
        }
        repaint();
        revalidate();
    }
}
