package org.GUI;

import org.model.cards.Card;
import org.tiles.TileSheet;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Gallery {

    public static final int wavesCount = 6;
    public static final int rockCount = 6;
    public static final int shipCount = 6;
    public static final int markerCount = 3;
    public static final int mineCount = 1;

    private static final String wavesPfad = "/waves/waves.png";
    private static final String rockPfad = "/rocks/Felsen_oben.png";
    private static final String shipPfad = "/ships/Schiffe.png";
    private static final String cardPfad = "/cards/cards.png";
    private static final String markerPfad = "/marker/Fieldmarker_64x32.png";
    private static final String minePfad = "/mine/Mine.png";
    private static final String shipHighlightPfad = "/ships/Schiff_ausgewaehlt.png";

    public Map<Integer, BufferedImage> waveAtlas;
    public Map<Integer, BufferedImage> rockAtlas;
    public Map<Integer, BufferedImage> shipAtlas;
    public Map<Integer, BufferedImage> markerAtlas;
    public Map<Integer, BufferedImage> mineAtlas;
    public Map<String, BufferedImage> cards;
    public BufferedImage shipHighlight;

    public static BufferedImage loadPicture(File file)
    {
        BufferedImage image = null;
        try{
            image =  ImageIO.read(file);
        }
        catch (IOException ioException)
        {
            System.err.println(ioException.getMessage());
        }
        return image;
    }

    public Gallery(){
        waveAtlas = loadFiles(wavesPfad, wavesCount);
        rockAtlas = loadFiles(rockPfad, rockCount);
        shipAtlas = loadFiles(shipPfad, shipCount);
        markerAtlas = loadFiles(markerPfad, markerCount);
        mineAtlas = loadFiles(minePfad, mineCount);
        shipHighlight = loadFile(shipHighlightPfad);
        cards = loadCards();
    }

    private Map<Integer, BufferedImage> loadFiles(String path, int count){
        TileSheet ts = TileSheet.getTiles(path);
        Map<Integer, BufferedImage> atlas = new HashMap<>();
        for (int i = 0; i < count; i++)
        {
            atlas.put(i, ts.getTile(i, 0));
        }
        return atlas;
    }

    private Map<String, BufferedImage> loadCards(){
        TileSheet cardSheet = TileSheet.getCards(cardPfad);
        Map<String, BufferedImage> cards = new HashMap<>();
        cards.put(Card.broadsideLeft, cardSheet.getCard(0, 0));
        cards.put(Card.broadsideRight, cardSheet.getCard(1, 0));
        cards.put(Card.ram, cardSheet.getCard(2, 0));
        cards.put(Card.maneuver, cardSheet.getCard(3, 0));
        cards.put(Card.hook, cardSheet.getCard(4, 0));
        cards.put(Card.steer, cardSheet.getCard(5, 0));
        cards.put(Card.layMines, cardSheet.getCard(6, 0));
        cards.put(Card.forwardOne, cardSheet.getCard(7, 0));
        cards.put(Card.forwardTwo, cardSheet.getCard(8, 0));
        return cards;
    }

    private BufferedImage loadFile(String path){
        TileSheet ts = TileSheet.getTiles(path);
        return ts.getTile(0,0);
    }

}
