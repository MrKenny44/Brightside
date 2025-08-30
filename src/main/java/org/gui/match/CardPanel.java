package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.model.cards.Card;
import org.gui.assets.TileSheet;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class CardPanel extends JPanel implements MouseListener
{
	public static final int CARD_WIDTH = (int) (TileSheet.CARD_WIDTH * 0.55);
	public static final int CARD_HEIGHT =(int) (TileSheet.CARD_HEIGHT * 0.55);
	private static final int LOAD_DELAY = 500;
	private static final int HOVER_DISTANCE = 10;

	private final transient Card card;
	private final transient Gallery gallery = Gallery.galleryInstance();
	private final transient MatchController matchController;
	private final Update updateMediator;
	private Timer hoverTimer;
	private boolean hovered = false;

	public CardPanel(Update updateMediator, Card card,
					 MatchController matchController, boolean clickable)
	{
		this.updateMediator = updateMediator;
		this.matchController = matchController;
		this.card = card;
		this.setFocusable(true);
		this.requestFocusInWindow();
		this.setPreferredSize(
				new Dimension(
						gallery.scaleWidth((CARD_WIDTH)),
						gallery.scaleHeight(CARD_HEIGHT + HOVER_DISTANCE)));
		this.setOpaque(false);
		this.setLayout(new FlowLayout(FlowLayout.CENTER));
		if (clickable)
		{
			this.addMouseListener(this);

			// Method Call Trigger Timer when hovering over card
			hoverTimer = new Timer(LOAD_DELAY, _ ->
			{
				if(hovered && card != null && cardIsStillInHand())
				{
					matchController.hoverCard(card);
					updateMediator.updateBoard();
				}
			});
			hoverTimer.setRepeats(false);
		}
	}


	@Override
	public void mouseClicked(MouseEvent e)
	{
		//Methode wird nicht benötigt
	}

	@Override
	public void mousePressed(MouseEvent e)
	{
		matchController.chooseCardAndExecuteIfReady(card);
		updateMediator.updateAll();
	}

	@Override
	public void mouseReleased(MouseEvent e)
	{
		//Methode wird nicht benötigt
	}

	@Override
	public void mouseEntered(MouseEvent e)
	{
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		hovered = true;
		hoverTimer.restart();
		repaint();
	}

	@Override
	public void mouseExited(MouseEvent e)
	{
		setCursor(Cursor.getDefaultCursor());
		hovered = false;
		hoverTimer.stop();
		matchController.stopHoveringCard();
		updateMediator.updateBoard();
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		int y = HOVER_DISTANCE;

		if(hovered)
		{
			y = 0;
		}
		g.drawImage(
			gallery.cards.get(card.getClass().toString()),
			0,
			y, // Bild nach oben verschieben
			gallery.scaleWidth(CARD_WIDTH),
			gallery.scaleHeight(CARD_HEIGHT),
			null
		);
	}

	private boolean cardIsStillInHand()
	{
		return matchController.currentHand().contains(card);
	}

}
