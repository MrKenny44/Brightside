package org.tiles;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class TileSheet {

    private BufferedImage tileSheet;
    public static final int TILE_WIDTH = 32;
    public static final int TILE_HEIGHT = 32;
    public static final int CARD_HEIGHT = 332; //332
    public static final int CARD_WIDTH = 182; //182

    public static TileSheet getTiles(String path){
        return new TileSheet(path);
    }

    public static TileSheet getCards(String path){
        return new TileSheet(path);
    }


    private TileSheet(String path)
    {
        try
        {
            tileSheet = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(path)));
        } catch (IOException e)
        {
            System.err.println("Beim Laden der Datei ist ein Fehler aufgetreten" + e);
        }
    }

    public BufferedImage getTile(int col, int row)
    {
        return tileSheet.getSubimage(col * TILE_WIDTH, row * TILE_HEIGHT, TILE_WIDTH, TILE_HEIGHT);
    }
    public BufferedImage getCard(int col, int row)
    {
        return tileSheet.getSubimage(col * CARD_WIDTH, row * CARD_HEIGHT, CARD_WIDTH, CARD_HEIGHT);
    }


}
