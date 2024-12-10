package org.tiles;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Objects;

public class TileSheet {

    private BufferedImage tileSheet;
    private int tileWidth;
    private int tileHeight;

    public TileSheet(String path, int tileWidth, int tileHeight) {
        try {
            //tileSheet = ImageIO.read(Objects.requireNonNull(getClass().getResource(path)));
            tileSheet = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e) {
            e.printStackTrace();
        }

        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
    }

    public BufferedImage getTile(int col, int row) {
        return tileSheet.getSubimage(col * tileWidth, row * tileHeight, tileWidth, tileHeight);
    }

}
