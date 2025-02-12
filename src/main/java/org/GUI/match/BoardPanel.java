package org.GUI.match;

import org.GUI.Gallery;
import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {
    int currentWaveTile;
    int currentRockTile;


    private int currentLoop = 0;
    private final Gallery gallery = Gallery.galleryInstance();

    final int TILE_SIZE = gallery.scaleWidth(64);


    public BoardPanel(int boardWidth, int boardHeight) {


        this.setLayout(new GridLayout(boardHeight, boardWidth));
        this.setOpaque(false);
        this.setPreferredSize(new Dimension(boardWidth*TILE_SIZE, boardHeight*TILE_SIZE));
        this.setBounds(0, 0, boardWidth*TILE_SIZE, boardHeight*TILE_SIZE);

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
