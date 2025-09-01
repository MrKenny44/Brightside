package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.model.cards.Card;
import org.gui.assets.TileSheet;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class CardPanel extends JPanel implements MouseListener, Update
{
	public static final int CARD_WIDTH = (int) (TileSheet.CARD_WIDTH * 0.55);
	public static final int CARD_HEIGHT = (int) (TileSheet.CARD_HEIGHT * 0.55);
	private static final int HIGHLIGHT_DISPLACEMENT_PXL = 10;


	private final transient Card card;
	private final transient Gallery gallery = Gallery.galleryInstance();
	private final transient MatchController matchController;
	private final Update updateMediator;
	private boolean shouldNotHighlight = false;
	private boolean mouseWasOverCardBefore = false;

	public CardPanel(
		Update updateMediator,
		Card card,
		MatchController matchController,
		boolean clickable)
	{
		this.updateMediator = updateMediator;
		this.matchController = matchController;
		this.card = card;
		this.setFocusable(true);
		this.requestFocusInWindow();
		this.setPreferredSize(
				new Dimension(
						gallery.scaleWidth((CARD_WIDTH)),
						gallery.scaleHeight(CARD_HEIGHT + HIGHLIGHT_DISPLACEMENT_PXL)));
		this.setOpaque(false);
		this.setLayout(new FlowLayout(FlowLayout.CENTER));

		this.addMouseListener(this);

		// noticeMouseHover();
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
		matchController.hoverCard(card);
		updateSouthPanel(); // only update self, others can stay the same.
		updateMediator.updateBoard();
	}

	@Override
	public void mouseExited(MouseEvent e)
	{
		matchController.stopHoveringCard();
		updateMediator.updateBoard();
		updateSouthPanel(); // only update self, others can stay the same.
		updateMediator.updateBoard();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		int y = shouldNotHighlight
			? 0
			: HIGHLIGHT_DISPLACEMENT_PXL;
		g.drawImage(
			gallery.cards.get(card.getClass().toString()),
			0,
			y, // Bild nach oben verschieben
			gallery.scaleWidth(CARD_WIDTH),
			gallery.scaleHeight(CARD_HEIGHT),
			null
		);
	}

	@Override
	public void updateNavigationPanel()
	{
		// No children to update
	}

	@Override
	public void updateBoard()
	{
		// No children to update
	}

	@Override
	public void updateSouthPanel()
	{
		//noticeMouseHover();

		shouldNotHighlight = matchController
			.chosenCard()
			.filter(chosen -> chosen.equals(card))
			.isPresent();
	}

	@Override
	public void updateScoreboard()
	{
		// No children to update
	}

	private void noticeMouseHover2()
	{
		var mouseIsOverCardNow = mouseIsOverCard();

		if(!mouseWasOverCardBefore && mouseIsOverCardNow)
		{
			matchController.hoverCard(card);
			updateMediator.updateBoard();
		}
		else if(mouseWasOverCardBefore && !mouseIsOverCardNow)
		{
			matchController.stopHoveringCard();
			updateMediator.updateBoard();
		}

		mouseWasOverCardBefore = mouseIsOverCardNow;
	}

	public boolean isOf(Card card)
	{
		return this.card.equals(card);
	}

	private boolean mouseIsOverCard()
	{
		return getMousePosition(true) != null;
	}
}
