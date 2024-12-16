package org.GUI.match;

import org.controller.MatchController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class FieldPanel extends JPanel {

    private MatchController controller;

    BoardPanel boardPanel;

    int lane;
    int progress;

    String marker;


    public FieldPanel(int lane, int progress, BoardPanel board, MatchController controller) {

        this.controller = controller;

        this.lane = lane;
        this.progress = progress;
        this.boardPanel = board;
        this.marker = "standard";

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

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(boardPanel.wavesAtlas.get(boardPanel.currentWaveTile), 0,0,boardPanel.TILE_SIZE, boardPanel.TILE_SIZE, null);
        g.drawImage(boardPanel.markerAtlas.get(marker), 2,2,boardPanel.TILE_SIZE-4, boardPanel.TILE_SIZE-4, null);

    }

}
