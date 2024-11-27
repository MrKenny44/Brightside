package org.GUI.match;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class oldBoardPanel extends JPanel implements MouseListener
{

    final int windowWidth, windowHeight;
    final int widthInFields, heightInFields;
    BufferedImage[] waves;
    BufferedImage standardMarker;

    int currentTile;
    public static final int TILE_SIZE = 48;
    Timer tileChangeTimer;

    int boardStartX;
    int boardStartY;
    int boardEndX;
    int boardEndY;

    public oldBoardPanel(int width, int height, int windowWidth, int windowHeight)
    {
        //this.setPreferredSize(new Dimension(1200, getHeight()));
        //this.setBackground(new Color(38, 52, 59));
        this.setOpaque(false);
        this.widthInFields = width;
        this.heightInFields = height;
        this.windowWidth = windowWidth;
        this.windowHeight = windowHeight;

        this.boardStartX = ( windowWidth / 2 ) -  (TILE_SIZE * widthInFields / 2);
        this.boardStartY = setBoardStartY();
        this.boardEndX = boardStartX + widthInFields * TILE_SIZE;
        this.boardEndY = boardStartY + heightInFields * TILE_SIZE;

        this.addMouseListener(this);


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

        int currentWidth = getWidth();
        int currentHeight = getHeight();

        double scaleX = currentWidth / (double) 1183;
        double scaleY = currentHeight / (double) 324;
        double scale = Math.min(scaleX, scaleY);

        int newWidth = (int) (1183 * scale);
        int newHeight = (int) (324 * scale);

        int offsetX = (currentWidth - newWidth) / 2;
        int offsetY = (currentHeight - newHeight) / 2;

        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(offsetX, offsetY);
        g2d.scale(scale, scale);

        drawWaves(g2d);
    }

    private void drawWaves(Graphics2D g)
    {
        g.setColor(new Color(255,255,255));
        for(int y = 0; y < heightInFields; y++)
        {
            for(int x = 0; x < widthInFields; x++)
            {
                g.drawImage(waves[currentTile], x*TILE_SIZE + boardStartX, y*TILE_SIZE + boardStartY, TILE_SIZE, TILE_SIZE, this);
                g.drawImage(standardMarker, x*TILE_SIZE+2 + boardStartX, y*TILE_SIZE+2 + boardStartY, TILE_SIZE-4, TILE_SIZE-4, this);
                g.drawLine(boardStartX, boardStartY, boardEndX, boardStartY); // top horizontal
                g.drawLine(boardStartX, boardStartY, boardStartX, boardEndY); // left vertical
                g.drawLine(boardStartX, boardEndY, boardEndX, boardEndY); // bottom horizontal
                g.drawLine(boardEndX, boardStartY, boardEndX, boardEndY); // right vertical
            }
        }
    }

    private void updateTile()
    {
        currentTile = (currentTile + 1) % 6;
        repaint();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        System.out.println(e.getX() + " " + e.getY());
    }

    @Override
    public void mousePressed(MouseEvent e) {


    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    public static void main(String[] args) {
        oldBoardPanel panel = new oldBoardPanel(12, 5, 600, 600);

        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setPreferredSize(new Dimension(panel.windowWidth, panel.windowHeight));
        frame.setResizable(false);

        frame.add(panel);
        frame.pack();
        frame.setVisible(true);

    }


    private int setBoardStartY() {
        return switch (heightInFields) {
            case 4 -> 64;
            case 5 -> 36;
            case 6 -> 16;
            default -> 0;
        };
    }



}
