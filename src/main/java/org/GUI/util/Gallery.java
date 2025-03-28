package org.GUI.util;

import org.model.cards.*;
import org.tiles.TileSheet;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;
public class Gallery
{
    private static Gallery INSTANCE;

    private static final int DEFAULT_MENU_FONT_SIZE = 50;
    private static final int DEFAULT_SCOREBOARD_FONT_SIZE = 25;
    private static final int DEFAULT_SCOREBOARD_HEADER_FONT_SIZE = 25;

    private static final int DEFAULT_WINDOW_HEIGHT = 1080;
    private static final int DEFAULT_WINDOW_WIDTH = 1920;

    public static final int WAVES_COUNT = 6;
    public static final int ROCK_COUNT = 6;
    public static final int SHIP_COUNT = 6;
    public static final int MARKER_COUNT = 3;
    public static final int MINE_COUNT = 1;

    private static final String wavesPfad = "/waves/waves.png";
    private static final String rockPfad = "/rocks/Felsen_oben.png";
    private static final String shipPfad = "/ships/Schiffe.png";
    private static final String cardPfad = "/cards/cards_ger.png";
    private static final String markerPfad = "/marker/Fieldmarker_64x32.png";
    private static final String minePfad = "/mine/Mine.png";
    private static final String shipHighlightPfad = "/ships/Schiff_ausgewaehlt.png";

    public ArrayList<BufferedImage> backgrounds = new ArrayList<>();
    public ArrayList<BufferedImage> waveAtlas;
    public ArrayList<BufferedImage> rockAtlas;
    public ArrayList<BufferedImage> shipAtlas;
    public ArrayList<BufferedImage> markerAtlas;
    public ArrayList<BufferedImage> mineAtlas;
    public ArrayList<BufferedImage> icons;
    public Map<String, BufferedImage> cards;
    public BufferedImage shipHighlight;

    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
    GraphicsDevice gd = ge.getDefaultScreenDevice();
    GraphicsConfiguration gc = gd.getDefaultConfiguration();
    AffineTransform transform = gc.getDefaultTransform();

    private final Map<GameFonts, Font> fontMap = new HashMap<>();

    public static BufferedImage loadPicture(String file)
    {
        BufferedImage image = null;
        try{
            image = ImageIO.read(Objects.requireNonNull(Gallery.class.getResourceAsStream(file)));
        }
        catch (IOException ioException)
        {
            System.err.println(ioException.getMessage());
        }
        return image;
    }

    public Font getFont(GameFonts fontName)
    {
        return fontMap.get(fontName);
    }

    public ImageIcon getIcon(int number)
    {
        BufferedImage image = icons.get(number);
      return new ImageIcon(image
              .getScaledInstance(
                  scaleWidth(image.getWidth()),
                  scaleHeight(image.getHeight()),
                  0)
          );
    }

    public int scaleWidth(int width)
    {
        int scaled;
        float temp = ((float) width / (float) DEFAULT_WINDOW_WIDTH * (float) gd.getDisplayMode().getWidth());
        double scaleX = 1 + (1 - transform.getScaleX());
        scaled = (int) (temp *scaleX);
        if(scaled <= 0)
        {
            return width;
        }
        return scaled;
    }

    public int scaleHeight(int height)
    {
        int scaled;
        float temp = ((float) height / (float) DEFAULT_WINDOW_HEIGHT * (float) gd.getDisplayMode().getHeight());
        double scaleY = 1 +(1 - transform.getScaleY());
        scaled = (int) (temp * scaleY);
        if (scaled <= 0)
        {
            return height;
        }
        return scaled;
    }

    private Gallery()
    {
        waveAtlas = loadFiles(wavesPfad, WAVES_COUNT);
        rockAtlas = loadFiles(rockPfad, ROCK_COUNT);
        shipAtlas = loadFiles(shipPfad, SHIP_COUNT);
        markerAtlas = loadFiles(markerPfad, MARKER_COUNT);
        mineAtlas = loadFiles(minePfad, MINE_COUNT);
        shipHighlight = loadFile(shipHighlightPfad);
        cards = loadCards();
        loadBackgrounds();
        fillFontMap();
        fillIcons();
    }

    public static Gallery galleryInstance()
    {
        if(INSTANCE == null)
        {
            INSTANCE = new Gallery();
        }
        return INSTANCE;
    }



    private ArrayList<BufferedImage> loadFiles(String path, int count)
    {
        TileSheet ts = TileSheet.getTiles(path);
        ArrayList<BufferedImage> atlas = new ArrayList<>();
        for (int i = 0; i < count; i++)
        {
            atlas.add(ts.getTile(i, 0));
        }
        return atlas;
    }

    private void loadBackgrounds()
    {
        backgrounds.add(loadPicture("/backgrounds/background.png"));
        backgrounds.add(loadPicture("/backgrounds/startscreen.png"));
    }

    private Map<String, BufferedImage> loadCards()
    {
        TileSheet cardSheet = TileSheet.getCards(cardPfad);
        Map<String, BufferedImage> cards = new HashMap<>();
        cards.put(String.valueOf(BroadsideLeft.class), cardSheet.getCard(0, 0));
        cards.put(String.valueOf(BroadsideRight.class), cardSheet.getCard(1, 0));
        cards.put(String.valueOf(Ram.class), cardSheet.getCard(2, 0));
        cards.put(String.valueOf(Maneuver.class), cardSheet.getCard(3, 0));
        cards.put(String.valueOf(Hook.class), cardSheet.getCard(4, 0));
        cards.put(String.valueOf(Steer.class), cardSheet.getCard(5, 0));
        cards.put(String.valueOf(LayMines.class), cardSheet.getCard(6, 0));
        cards.put(String.valueOf(ForwardOne.class), cardSheet.getCard(7, 0));
        cards.put(String.valueOf(ForwardTwo.class), cardSheet.getCard(8, 0));
        return cards;
    }

    @SuppressWarnings("SameParameterValue")
    private BufferedImage loadFile(String path)
    {
        TileSheet ts = TileSheet.getTiles(path);
        return ts.getTile(0,0);
    }


    private void fillFontMap()
    {
        fontMap.put(GameFonts.MENU_FONT, new Font("Dialog", Font.BOLD, calcFontSizes(DEFAULT_MENU_FONT_SIZE)));
        fontMap.put(GameFonts.SCOREBOARD_FONT,new Font("Dialog", Font.BOLD, calcFontSizes(DEFAULT_SCOREBOARD_FONT_SIZE)));
        fontMap.put(GameFonts.SCOREBOARD_HEADER_FONT, new Font("Dialog", Font.BOLD, calcFontSizes(DEFAULT_SCOREBOARD_HEADER_FONT_SIZE)));
        fontMap.put(GameFonts.BUTTON_FONT,new Font(Font.DIALOG, Font.BOLD, calcFontSizes(15)));
        fontMap.put(GameFonts.MANUAL_FONT,new Font(Font.DIALOG, Font.PLAIN, calcFontSizes(20)));
        fontMap.put(GameFonts.GAME_OVER_FONT,new Font(Font.DIALOG, Font.BOLD, calcFontSizes(180)));

    }

    private void fillIcons()
    {
        icons = new ArrayList<>();
        icons.add(loadPicture("/icons/Back.png"));
        icons.add(loadPicture("/icons/Conf.png"));
        icons.add(loadPicture("/icons/Manual.png"));
        icons.add(loadPicture("/icons/Next.png"));
        icons.add(loadPicture("/icons/Safe.png"));
    }

    private int calcFontSizes(int defaultSize)
    {
        int scale;
        float temp =  ((float)defaultSize / (float) DEFAULT_WINDOW_HEIGHT * (float)gd.getDisplayMode().getHeight());
        double scaleX = 1 + (1 - transform.getScaleX());
        scale =  (int) (temp* scaleX);
        if(scale <= 0)
        {
            return defaultSize;
        }
        return scale;
    }
}
