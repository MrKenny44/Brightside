package org.GUI;

import org.model.Card;
import org.model.Coordinate;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class BoardPanel extends JPanel
{

    final int widthInFields, heightInFields;
    BufferedImage[] waves;
    BufferedImage standardMarker;
    int currentTile;
    public static final int TILE_SIZE = 48;
    Timer tileChangeTimer;

    Card clickedCard;
    Coordinate[] clickedCoordinates;



    public BoardPanel(int width, int height)
    {
        this.setPreferredSize(new Dimension(TILE_SIZE * width, TILE_SIZE * height));
        this.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.BLACK));
        this.setBackground(new Color(230, 205, 129));
        this.widthInFields = width;
        this.heightInFields = height;
        waves = new BufferedImage[6];
        standardMarker = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);

        getTextures();

        currentTile = 0;
        tileChangeTimer = new Timer(200, (ActionEvent e) -> updateTile());
        tileChangeTimer.start();
    }


    private void getTextures()
    {

        try
        {
            for (int i = 0; i < waves.length; i++)
            {
                waves[i] = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/waves/Wellen" + i + ".png")));
            }
            standardMarker = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/marker/standardmarker.png")));

        } catch (IOException e)
        {
            e.printStackTrace();
        }

        for (int i = 0; i < waves.length; i++)
        {
            try
            {
                waves[i] = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/waves/Wellen" + i + ".png")));
            }
            catch(IOException e)
            {
                e.printStackTrace();
            }
        }
    }

    public void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        drawWaves(g);
    }

    public void drawWaves(Graphics g)
    {
        for(int y = 0; y < heightInFields; y++)
        {
            for(int x = 0; x < widthInFields; x++)
            {
                g.drawImage(waves[currentTile], x*TILE_SIZE, y*TILE_SIZE, TILE_SIZE, TILE_SIZE, this);
                g.drawImage(standardMarker, x*TILE_SIZE+2, y*TILE_SIZE+2, TILE_SIZE-4, TILE_SIZE-4, this);
            }
        }
    }

    private void updateTile()
    {
        currentTile = (currentTile + 1) % 6;
        repaint();
    }

    public static void main(String[] args)
    {
        // Erstelle das Fenster
        JFrame frame = new JFrame("Tile Animation");
        BoardPanel panel = new BoardPanel(5,20);
        frame.add(panel);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }


}
