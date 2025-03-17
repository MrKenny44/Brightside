package org.tiles;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class TileSheet {

    private BufferedImage tileSheet;
    public static final int tileWidth = 32;
    public static final int tileHeight = 32;
    public static final int cardHeight = 332; //332
    public static final int cardWidth = 182; //182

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
            //tileSheet = ImageIO.read(Objects.requireNonNull(getClass().getResource(path)));
            tileSheet = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public BufferedImage getTile(int col, int row)
    {
        return tileSheet.getSubimage(col * tileWidth, row * tileHeight, tileWidth, tileHeight);
    }
    public BufferedImage getCard(int col, int row)
    {
        return tileSheet.getSubimage(col * cardWidth, row * cardHeight, cardWidth, cardHeight);
    }


}
