package org.gui.manual;

import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.gui.assets.TileSheet;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

public class ManualPanel extends JPanel
{

	private static final Gallery gallery = Gallery.galleryInstance();
	private static final int DEFAULT_BORDER =  gallery.scaleWidth(5);
	private static final int TITLE_BORDER =  gallery.scaleWidth(2);
	private static final int MANUEL_ELEMENT_WIDTH = 1500;
	private static final int SCALE_FACTOR = 3;
	private final String title;
	private final String text;
	private final transient BufferedImage[] pics;

	public ManualPanel(String title, String text, BufferedImage... pics)
	{
		this.title = title;
		this.text = text;
		this.pics = pics;

		setup();
	}

	private void setup()
	{
		this.setBorder(
				BorderFactory.createEmptyBorder(
						DEFAULT_BORDER,
						DEFAULT_BORDER,
						DEFAULT_BORDER,
						DEFAULT_BORDER));
		this.setBackground(Color.LIGHT_GRAY);


		JPanel innerPanel = new JPanel();
		innerPanel.setLayout(new BorderLayout());
		innerPanel.setBorder(new LineBorder(Color.DARK_GRAY, DEFAULT_BORDER));

		innerPanel.add(titelPanel(), BorderLayout.NORTH);
		innerPanel.add(picturePanel(), BorderLayout.CENTER);
		innerPanel.add(textArea(), BorderLayout.SOUTH);

		innerPanel.setAlignmentX(Label.LEFT);
		this.add(innerPanel);
	}

	private BufferedImage scaleImage (BufferedImage bufferedImage)
	{
		int width = bufferedImage.getWidth();
		int height = bufferedImage.getHeight();

		if (width <= TileSheet.TILE_WIDTH && height <= TileSheet.TILE_HEIGHT)
		{

			BufferedImage resizedImage = new BufferedImage(width * SCALE_FACTOR,
					height * SCALE_FACTOR, bufferedImage.getType());
			Graphics2D g2d = resizedImage.createGraphics();

			// Activate scaling
			g2d.setRenderingHint(
					RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BICUBIC);

			// Scale and draw image
			g2d.drawImage(bufferedImage, 0, 0, width * SCALE_FACTOR,
					height * SCALE_FACTOR, null);
			g2d.dispose();

			return resizedImage;
		}

		return bufferedImage;
	}

	private JPanel titelPanel()
	{

		JPanel widthPanel = new JPanel();
		widthPanel.setPreferredSize(
				new Dimension(
						gallery.scaleWidth(MANUEL_ELEMENT_WIDTH),
						gallery.scaleHeight(1)));
		widthPanel.setVisible(true);

		JPanel titlePanel = new JPanel();
		titlePanel.setLayout(new BorderLayout());
		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_HEADER_FONT));
		titlePanel.setBorder(BorderFactory.createMatteBorder(0,0, TITLE_BORDER,
				0, Color.DARK_GRAY));
		titlePanel.add(titleLabel, BorderLayout.NORTH);
		titlePanel.add(widthPanel, BorderLayout.CENTER);
		return  titlePanel;
	}

	private JPanel picturePanel()
	{
		JPanel picturePanel = new JPanel();
		picturePanel.setLayout(new GridLayout(1, 4));

		for(BufferedImage pic : pics)
		{
			pic = scaleImage(pic);
			JLabel picLabel = new JLabel();
			picLabel.setIcon(new ImageIcon(pic));
			picLabel.setBorder(
					BorderFactory.createEmptyBorder(
							DEFAULT_BORDER,
							DEFAULT_BORDER,
							DEFAULT_BORDER,
							DEFAULT_BORDER));
			picturePanel.add(picLabel);
		}
		picturePanel.revalidate();
		picturePanel.repaint();
		return picturePanel;
	}

	private JTextArea textArea()
	{
		JTextArea textArea = new JTextArea();
		textArea.setText(text);
		textArea.setEditable(false);
		textArea.setFont(gallery.getFont(GameFonts.MANUAL_FONT));
		return textArea;
	}
}
