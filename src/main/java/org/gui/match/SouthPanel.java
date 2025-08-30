package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.model.match.Loadout;
import org.gui.assets.TileSheet;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class SouthPanel extends JPanel implements Update
{
	private static final double SCALAR = 0.55;
	private static final int CARD_WIDTH = (int) (TileSheet.CARD_WIDTH * SCALAR);
	private static final int CARD_HEIGHT = (int) (TileSheet.CARD_HEIGHT * SCALAR);
	private static final int HORIZONTAL_BORDER_DRAW_PILES = 100;
	private static final int VERTICAL_BORDER_DRAW_PILES = 0;
	private static final int DRAW_PANEL_WIDTH = 400;
	private static final int DRAW_PANEL_HEIGHT = 250;

	private final transient Gallery gallery = Gallery.galleryInstance();
	private final transient BufferedImage cardBack = Gallery.loadPicture("/cards/CardBack.png");
	private final transient MatchController controller;

	//private final CardsPanel cardsPanel;
	private final JLabel drawPileNumber = new JLabel();
	private final JLabel discardPileNumber = new JLabel();

	private final List<Update> children = new ArrayList<>();


	public SouthPanel(Update updateMediator, MatchController controller)
	{
		this.controller = controller;
		this.setLayout(new BorderLayout());
		this.setOpaque(false);
		var cardsPanel = new CardsPanel(updateMediator, controller);

		this.children.add(cardsPanel);

		setupPiles();

		JPanel right = new JPanel();
		right.setBackground(Color.WHITE);
		this.add(cardsPanel, BorderLayout.CENTER);
		this.add(configPile("Deck", drawPileNumber), BorderLayout.EAST);
		this.add(configPile("Ablagestapel", discardPileNumber), BorderLayout.WEST);
		updatePiles();
	}

	private JPanel configPile(String text, JLabel label)
	{
		JPanel pile = pilePanel(text);
		JPanel innerPanel = new JPanel();
		innerPanel.setOpaque(false);
		JPanel drawPile = new JPanel()
		{
			@Override
			public void paintComponent(Graphics g)
			{
				g.drawImage(cardBack,0, 0,
						gallery.scaleWidth(CARD_WIDTH),
						gallery.scaleHeight(CARD_HEIGHT),
						null);
			}
		};
		drawPile.setPreferredSize(new Dimension(
				gallery.scaleWidth(CARD_WIDTH),
				gallery.scaleHeight(CARD_HEIGHT)
		));

		drawPile.setBorder(new EmptyBorder(
				gallery.scaleHeight(VERTICAL_BORDER_DRAW_PILES),
				gallery.scaleWidth(HORIZONTAL_BORDER_DRAW_PILES),
				gallery.scaleHeight(VERTICAL_BORDER_DRAW_PILES),
				gallery.scaleWidth(HORIZONTAL_BORDER_DRAW_PILES)
		));
		drawPile.setBackground(Color.GRAY);
		drawPile.add(label);
		innerPanel.add(drawPile);
		pile.add(innerPanel, BorderLayout.CENTER);
		return pile;
	}

	private JPanel pilePanel(String text)
	{
		JPanel pile = new JPanel();
		pile.setLayout(new BorderLayout());
		pile.setOpaque(false);
		pile.setPreferredSize(new Dimension(
				gallery.scaleWidth(DRAW_PANEL_WIDTH),
				gallery.scaleHeight(DRAW_PANEL_HEIGHT)
		));
		JPanel textPanel = new JPanel();
		textPanel.setOpaque(false);
		JLabel textLabel = new JLabel(text);
		textLabel.setFont(gallery.getFont(GameFonts.SCOREBOARD_HEADER_FONT));
		textLabel.setForeground(Color.BLACK);
		textLabel.setHorizontalAlignment(SwingConstants.CENTER);
		textPanel.add(textLabel);
		pile.add(textPanel, BorderLayout.NORTH);

		return pile;
	}

	private void setupPiles()
	{
		int border = gallery.scaleWidth(5);
		drawPileNumber.setBorder(new EmptyBorder(border,border,border,border));
		discardPileNumber.setBorder(new EmptyBorder(border,border,border,border));
		drawPileNumber.setForeground(Color.WHITE);
		discardPileNumber.setForeground(Color.WHITE);
		drawPileNumber.setFont(gallery.getFont(GameFonts.MANUAL_FONT));
		discardPileNumber.setFont(gallery.getFont(GameFonts.MANUAL_FONT));
	}

	private void updatePiles()
	{
		Loadout loadout = controller.currentPlayer().loadout();
		int drawPileSize = loadout.getDrawPile().size();
		int discardPileSize = loadout.getDiscardPile().size();

		drawPileNumber.setText(Integer.toString(drawPileSize));
		discardPileNumber.setText(Integer.toString(discardPileSize));
		this.revalidate();
		this.repaint();
	}

	@Override
	public void updateNavigationPanel()
	{
		for(var child : children)
		{
			child.updateNavigationPanel();
		}
	}

	@Override
	public void updateBoard()
	{
		for(var child : children)
		{
			child.updateBoard();
		}
	}

	@Override
	public void updateSouthPanel()
	{
		updatePiles();

		for(var child : children)
		{
			child.updateSouthPanel();
		}
	}

	@Override
	public void updateScoreBoard()
	{
		for(var child : children)
		{
			child.updateScoreBoard();
		}
	}
}