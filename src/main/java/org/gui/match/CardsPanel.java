package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.LayoutUtils;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.model.cards.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CardsPanel extends JPanel implements Update
{

    private static final int SCROLL_INCREMENT = 30;

	private final transient MatchController matchController;
	private final Update updateMediator;
	private final Gallery gallery = Gallery.galleryInstance();
	private JPanel innerPanel;

	JButton informationMessage;
	JButton transcriptMessage;

	boolean clickable;

	public CardsPanel(Update updateMediator, MatchController matchController)
	{
		this.updateMediator = updateMediator;
		this.matchController = matchController;
		this.setLayout(new BorderLayout());
		this.setPreferredSize(
			new Dimension(
				0,
				gallery.scaleHeight(CardPanel.CARD_HEIGHT + 80)
			));


		informationMessage = LayoutUtils.configureInvisibleButton("",
				gallery.scaleHeight(800), gallery.scaleHeight(30), GameFonts.BUTTON_FONT);
		this.add(informationMessage, BorderLayout.NORTH);

		transcriptMessage = LayoutUtils.configureInvisibleButton("",
				gallery.scaleHeight(800), gallery.scaleHeight(30), GameFonts.BUTTON_FONT);
		this.add(transcriptMessage, BorderLayout.SOUTH);

		this.setOpaque(false);
		setup();
		updateCards();
	}

	private void setup()
	{
		innerPanel = new JPanel();
		innerPanel.setPreferredSize(
			new Dimension(0,
				gallery.scaleHeight(CardPanel.CARD_HEIGHT + 20)
			));
		innerPanel.setOpaque(false);

		JScrollPane jspPane = new JScrollPane(innerPanel);
		jspPane.setOpaque(false);
		jspPane.setViewportBorder(null);
		jspPane.setBorder(null);

		jspPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		jspPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
		jspPane.getViewport().setOpaque(false);
		JScrollBar horizontal = jspPane.getHorizontalScrollBar();
		horizontal.setVisible(false);
		horizontal.setUnitIncrement(SCROLL_INCREMENT);
		horizontal.setOpaque(false);
		this.add(jspPane);
	}

	public void updateCards()
	{
		List<Card> playerHand = matchController.currentHand();

		innerPanel.removeAll();

		for(Card c: playerHand)
		{
			innerPanel.add(new CardPanel(this.updateMediator, c, matchController, clickable));
		}
		revalidate();
		repaint();
	}

	public void changeCardClickability(boolean clickable)
	{
		this.clickable = clickable;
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
		changeCardClickability(matchController.currentPlayerIsHuman());
		updateInputPrompt();
		updatePreviousMoveText();
		updateCards();

		revalidate();
		repaint();
	}

	public void updateInputPrompt()
	{
		var playerName = matchController.currentPlayer().name();
		final String msg;

		if(matchController.isGameOver())
		{
			msg = "Spiel beendet.";
		}
		else if(matchController.currentPlayerIsComputer())
		{
			msg = "Computergegner %s macht seinen Zug...".formatted(playerName);

		}
		else if(matchController.chosenCard().isEmpty())
		{
			msg = "Spiele eine Karte, %s!".formatted(playerName);
		}
		else
		{
			msg = "Wähle dein/e Zielfeld/er auf dem Spielfeld aus, %s!".formatted(playerName);
		}

		informationMessage.setText(msg);
	}

	@Override
	public void updateScoreboard()
	{
		// No children to update
	}

	private void updatePreviousMoveText()
	{
		var eachLine = matchController.getTranscript().split("\n");
		var lastLine = eachLine[eachLine.length - 1];

		var text = lastLine.isEmpty()
			? ""
			: "Letzter Spielzug: %s".formatted(lastLine);

		transcriptMessage.setText(LayoutUtils.createJLabelText(text));
	}
}
