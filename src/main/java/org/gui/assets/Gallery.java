package org.gui.assets;

import org.model.cards.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;
import java.util.List;

/**
 * <p>Diese Klasse verwaltet die Sprites und Fonts für die grafische Oberfläche.</p>
 *
 * <p>Diese Klasse implementiert das <strong>Singleton Pattern</strong>:</p>
 *
 * <p>Beim Programmstart wird eine Instanz dieser Klasse erstellt. Anschließend referenziert jeder
 * Aufruf nur noch diese Instanz. Dadurch wird sichergestellt, dass alle Assets nur einmal in den
 * Speicher geladen werden.</p>
 */
public class Gallery
{
	private static final Gallery instance = new Gallery();

	private static final int DEFAULT_MENU_FONT_SIZE = 50;
	private static final int DEFAULT_SCOREBOARD_FONT_SIZE = 25;
	private static final int DEFAULT_SCOREBOARD_HEADER_FONT_SIZE = 25;

	private static final int DEFAULT_WINDOW_HEIGHT = 1080;
	private static final int DEFAULT_WINDOW_WIDTH = 1920;

	public static final int WAVES_COUNT = 6;
	public static final int ROCK_COUNT = 6;
	public static final int SHIP_COUNT = 10;
	public static final int MARKER_COUNT = 3;
	public static final int MINE_COUNT = 1;

	private static final String WAVES_PFAD = "/waves/waves.png";
	private static final String ROCK_PFAD = "/rocks/Felsen_oben.png";
	private static final String SHIP_PFAD = "/ships/Schiffe10.png";
	private static final String CARD_PFAD = "/cards/cards_ger.png";
	private static final String MARKER_PFAD = "/marker/Fieldmarker_64x32.png";
	private static final String MINE_PFAD = "/mine/Mine.png";
	private static final String SHIP_HIGHLIGHT_PFAD = "/ships/Schiff_ausgewaehlt.png";

	public List<BufferedImage> backgrounds = new ArrayList<>();
	public List<BufferedImage> waveAtlas;
	public List<BufferedImage> rockAtlas;
	public List<BufferedImage> shipAtlas;
	public List<BufferedImage> markerAtlas;
	public List<BufferedImage> mineAtlas;
	public List<BufferedImage> icons;
	public Map<String, BufferedImage> cards;
	public BufferedImage shipHighlight;

	public static final Color SIGNATURE_BLUE = new Color(0, 76, 108);
	public static final Color DARK_BLUE_TEXT = new Color(0, 13, 77);
	public static final Color TRANSPARENT_GREY = new Color(213, 213, 213, 200);

	GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
	GraphicsDevice gd = ge.getDefaultScreenDevice();
	GraphicsConfiguration gc = gd.getDefaultConfiguration();
	AffineTransform transform = gc.getDefaultTransform();

	private final EnumMap<GameFonts, Font> fontMap = new EnumMap<>(GameFonts.class);

	public static BufferedImage loadPicture(String file)
	{
		BufferedImage image = null;
		try
		{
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

	private Gallery()
	{
		waveAtlas = loadFiles(WAVES_PFAD, WAVES_COUNT);
		rockAtlas = loadFiles(ROCK_PFAD, ROCK_COUNT);
		shipAtlas = loadFiles(SHIP_PFAD, SHIP_COUNT);
		markerAtlas = loadFiles(MARKER_PFAD, MARKER_COUNT);
		mineAtlas = loadFiles(MINE_PFAD, MINE_COUNT);
		shipHighlight = loadFile(SHIP_HIGHLIGHT_PFAD);
		cards = loadCards();
		loadBackgrounds();
		fillFontMap();
		fillIcons();
	}

	/**
	 * Diese Methode erlaubt Zugriff auf die Instance der Gallery Klasse und ist Teil des
	 * <strong>Singleton Patterns</strong>.
	 * @return instance : Instanz der Gallery Klasse
	 */
	public static Gallery galleryInstance()
	{
		return instance;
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
		TileSheet cardSheet = TileSheet.getCards(CARD_PFAD);
		cards = new HashMap<>();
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

	// Der Parameter ist momentan immer gleich,
	// jedoch ist für die Skalierbarkeit kein fester Wert hinterlegt.
	private BufferedImage loadFile(@SuppressWarnings("SameParameterValue") String path)
	{
		TileSheet ts = TileSheet.getTiles(path);
		return ts.getTile(0,0);
	}


	private void fillFontMap()
	{
		fontMap.put(
				GameFonts.MENU_FONT,
				new Font(Font.DIALOG, Font.BOLD, calcFontSizes(DEFAULT_MENU_FONT_SIZE)));

		fontMap.put(
				GameFonts.SCOREBOARD_FONT,
				new Font(Font.DIALOG, Font.BOLD, calcFontSizes(DEFAULT_SCOREBOARD_FONT_SIZE)));

		fontMap.put(
				GameFonts.SCOREBOARD_HEADER_FONT,
				new Font(
						Font.DIALOG,
						Font.BOLD,
						calcFontSizes(DEFAULT_SCOREBOARD_HEADER_FONT_SIZE)));

		fontMap.put(
				GameFonts.BUTTON_FONT,
				new Font(Font.DIALOG, Font.BOLD, calcFontSizes(15)));

		fontMap.put(
				GameFonts.MANUAL_FONT,
				new Font(Font.DIALOG, Font.PLAIN, calcFontSizes(20)));

		fontMap.put(
				GameFonts.GAME_OVER_FONT,
				new Font(Font.DIALOG, Font.BOLD, calcFontSizes(180)));

		fontMap.put(
				GameFonts.INFO_FONT,
				new Font(Font.DIALOG, Font.BOLD, calcFontSizes(12)));


	}

	private void fillIcons()
	{
		icons = new ArrayList<>();
		icons.add(loadPicture("/icons/Back.png"));
		icons.add(loadPicture("/icons/Conf.png"));
		icons.add(loadPicture("/icons/Manual.png"));
		icons.add(loadPicture("/icons/Next.png"));
		icons.add(loadPicture("/icons/Safe.png"));
		icons.add(loadPicture("/icons/Transkript.png"));
	}

	public int scaleWidth(int width)
	{
		double resolutionScale = (double) gd.getDisplayMode().getWidth() / DEFAULT_WINDOW_WIDTH;
		return (int) (width * resolutionScale / getScaleFactor());
	}

	public int scaleHeight(int height)
	{
		double resolutionScale = (double) gd.getDisplayMode().getHeight() / DEFAULT_WINDOW_HEIGHT;
		return (int) (height * resolutionScale / getScaleFactor());
	}

	private int calcFontSizes(int defaultSize)
	{
		double resolutionScale = (double) gd.getDisplayMode().getHeight() / DEFAULT_WINDOW_HEIGHT;
		return (int) (defaultSize * resolutionScale / getScaleFactor());
	}

	public double getScaleFactor()
	{
		return Toolkit.getDefaultToolkit().getScreenResolution() / 96.0;
	}
}
