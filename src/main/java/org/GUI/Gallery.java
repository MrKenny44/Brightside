package org.GUI;

import org.tiles.TileSheet;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class Gallery {

    public static final int wavesCount = 6;
    public static final int rockCount = 6;
    public static final int shipCount = 6;

    private static final String wavesPfad = "/waves/waves.png";
    private static final String rockPfad = "/rocks/Felsen_oben.png";
    private static final String shipPfad = "/ships/Schiffe.png";

    public Map<Integer, BufferedImage> waveAtlas;
    public Map<Integer, BufferedImage> rockAtlas;
    public Map<Integer, BufferedImage> shipAtlas;

    public Gallery(){
        waveAtlas = loadFiles(wavesPfad, wavesCount);
        rockAtlas = loadFiles(rockPfad, rockCount);
        shipAtlas = loadFiles(shipPfad, shipCount);
    }

    private Map<Integer, BufferedImage> loadFiles(String path, int count){
        TileSheet ts = new TileSheet(path);
        Map<Integer, BufferedImage> atlas = new HashMap<>();
        for (int i = 0; i < count; i++)
        {
            atlas.put(i, ts.getTile(i, 0));
        }
        return atlas;
    }
}
