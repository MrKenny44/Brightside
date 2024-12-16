package org.tiles;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class TileSheet {

    private BufferedImage tileSheet;
    private int tileWidth = 32;
    private int tileHeight = 32;

    public TileSheet(String path) {
        try {
            //tileSheet = ImageIO.read(Objects.requireNonNull(getClass().getResource(path)));
            tileSheet = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public TileSheet(String path, int width, int height) {
        this.tileHeight = height;
        this.tileWidth = width;
        try {
            //tileSheet = ImageIO.read(Objects.requireNonNull(getClass().getResource(path)));
            tileSheet = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public BufferedImage getTile(int col, int row) {
        return tileSheet.getSubimage(col * tileWidth, row * tileHeight, tileWidth, tileHeight);
    }

}
