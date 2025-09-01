package org.gui.manual;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import org.gui.assets.Gallery;
import org.gui.windowing.WindowManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public class Manual extends JDialog
{
	private static final Gson gson = new GsonBuilder()
			.setPrettyPrinting()
			.create();

	private static final String MANUAL_FILE = "/Manual.json";
	private static final Gallery gallery = Gallery.galleryInstance();
	private static final int BORDER = gallery.scaleWidth(5);
	private static final int MANUAL_WIDTH = 1600;
	private static final int MANUAL_HEIGHT = 1080;
	private static final int TASKBAR_SIZE = 20;
	private static final int SCROLL_INCREMENT = 30;

	public Manual(WindowManager windowManager)
	{
		setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				windowManager.closeManualDialog();
			}
		});
		this.setAlwaysOnTop(true);
		this.setPreferredSize(
			new Dimension(
				gallery.scaleWidth(MANUAL_WIDTH),
				gallery.scaleHeight(MANUAL_HEIGHT)));
		this.setTitle("Spielanleitung");
		BufferedImage image = Gallery.loadPicture("/icons/Manual.png");
		this.setIconImage(image);
		setup();
		this.pack();

		// Height should not include taskbar
		this.setSize(this.getWidth(), this.getHeight() - TASKBAR_SIZE);
		this.setVisible(true);
		this.setLocationRelativeTo(null);
	}

	private void setup()
	{
		JPanel scrollPanel = new JPanel();
		scrollPanel.setBackground(Color.GRAY);
		scrollPanel.setLayout(new BoxLayout(scrollPanel, BoxLayout.Y_AXIS));
		scrollPanel.setBorder(
				BorderFactory.createEmptyBorder(BORDER, BORDER, BORDER, BORDER));
		List<ManualElement> manualElements = getManuel();

		for(ManualElement me: manualElements)
		{
			scrollPanel.add(new ManualPanel(me.title(), me.text(), loadImages(me.picPath())));
		}

		JScrollPane jspPane = new JScrollPane(scrollPanel);
		jspPane.createVerticalScrollBar();
		jspPane.setVisible(true);
		JScrollBar vertical = jspPane.getVerticalScrollBar();
		vertical.setUnitIncrement(SCROLL_INCREMENT);
		this.add(jspPane);
		SwingUtilities.invokeLater(() -> vertical.setValue(vertical.getMinimum()));
	}

	private ManualElement deserialize(JsonElement jsonElement)
	{
		return gson.fromJson(jsonElement, ManualElement.class);
	}

	private List<ManualElement> getManuel()
	{
		List<ManualElement> manualElements = new ArrayList<>();

		try
		(
			InputStream inputStream = getClass().getResourceAsStream(MANUAL_FILE);
			JsonReader reader
				= new JsonReader(
						new InputStreamReader(
								Objects.requireNonNull(inputStream),
								StandardCharsets.UTF_8))
		)
		{
			JsonElement jsonElement = JsonParser.parseReader(reader);
			JsonArray jsonArray
					= jsonElement.getAsJsonObject().getAsJsonArray("Anleitungsinhalt");
			for(JsonElement jm: jsonArray)
			{
				manualElements.add(deserialize(jm));
			}
		}
		catch (IOException ioException)
		{
			Logger logger = Logger.getLogger(getClass().getName());
			logger.warning(ioException.getMessage());
		}
		return manualElements;
	}

	private BufferedImage[] loadImages(List<String> picPath)
	{
		BufferedImage[] pics;
		int length = picPath.size();
		pics = new BufferedImage[length];

		for(int i = 0; i < length; i++)
		{
			pics[i] = Gallery.loadPicture(picPath.get(i));
		}
		return pics;
	}
}
