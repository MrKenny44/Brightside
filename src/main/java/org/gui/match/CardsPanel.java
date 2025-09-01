package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Layout;
import org.gui.assets.Gallery;
import org.gui.assets.GameFonts;
import org.util.Pool;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CardsPanel extends JPanel implements Update
{

    private static final int SCROLL_INCREMENT = 30;
	private static final int TEXT_FIELD_HEIGHT = 30;
	private static final int TEXT_FIELD_WIDTH = 800;

	private final transient MatchController matchController;
	private final transient Update updateMediator;
	private final transient Gallery gallery = Gallery.galleryInstance();
	private JPanel innerPanel;

	private final transient Pool<CardPanel> cardPanels = new Pool<>();
	private final List<Update> children = new ArrayList<>();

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
				panelHeight()
			));


		informationMessage = Layout.configureInvisibleButton("",
				TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT, GameFonts.BUTTON_FONT);
		this.add(informationMessage, BorderLayout.NORTH);

		transcriptMessage = Layout.configureInvisibleButton("",
				TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT, GameFonts.BUTTON_FONT);
		this.add(transcriptMessage, BorderLayout.SOUTH);

		this.setOpaque(false);
		setup();
		updateCards();
	}

	private void setup()
	{
		innerPanel = new JPanel();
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
		var playerHand = matchController.currentHand();

		// Add new panel to pool if no panel existed for it at all:
		for(var card : playerHand)
		{
			cardPanels.putActiveIfNoneMatch(
				panel -> panel.isOf(card),
				() -> new CardPanel(this.updateMediator, card, matchController));
		}

		// Activate panels where the corresponding card is on hand:
		cardPanels.activateWhere(
			panel -> playerHand.stream().anyMatch(panel::isOf));

		// Deactivate panels where the corresponding card is not on hand:
		cardPanels.deactivateWhere(
			panel -> playerHand.stream().noneMatch(panel::isOf));

		// Reset, so only active panels are shown.
		innerPanel.removeAll();
		for(var activePanel : cardPanels.actives())
		{
			innerPanel.add(activePanel);
			children.add(activePanel);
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
		Update.updateNavigationPanelForAll(children);
	}

	@Override
	public void updateBoard()
	{
		Update.updateBoardPanelForAll(children);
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

		Update.updateSouthPanelForAll(children);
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
		Update.updateScoreboardForAll(children);
	}

	private void updatePreviousMoveText()
	{
		var eachLine = matchController.getTranscript().split("\n");
		var lastLine = eachLine[eachLine.length - 1];

		var text = lastLine.isEmpty()
			? ""
			: "Letzter Spielzug: %s".formatted(lastLine);

		transcriptMessage.setText(Layout.createJLabelText(text));
	}

	private int panelHeight()
	{
		int cardHeight = gallery.scaleHeight(CardPanel.CARD_HEIGHT);
		return gallery.scaleHeight(TEXT_FIELD_HEIGHT * 2) + cardHeight;
	}
}
