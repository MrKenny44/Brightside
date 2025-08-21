package org.gui.match;

import org.controller.MatchController;
import org.gui.util.LayoutUtils;
import org.gui.util.Gallery;
import org.gui.util.GameFonts;
import org.model.cards.*;
import org.observer.UIState;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CardsPanel extends JPanel
{

    private static final int SCROLL_INCREMENT = 30;

	private final MatchPanel matchPanel;
	private final MatchController matchController;
	private JPanel innerPanel;

	JButton informationMessage;
	JButton transcriptMessage;

	boolean clickable;

	public CardsPanel(MatchPanel matchPanel, MatchController matchController)
	{
		this.matchPanel = matchPanel;
		this.matchController = matchController;
		this.setLayout(new BorderLayout());
        Gallery gallery = Gallery.galleryInstance();
        this.setMinimumSize(new Dimension(0, gallery.scaleHeight(CardPanel.CARD_HEIGHT+20)));
		this.setPreferredSize(new Dimension(0, gallery.scaleHeight(CardPanel.CARD_HEIGHT+20)));
		this.setMaximumSize(new Dimension(0, gallery.scaleHeight(CardPanel.CARD_HEIGHT)));


		informationMessage = LayoutUtils.configureInvisibleButton("",
				800, 30, GameFonts.BUTTON_FONT);
		this.add(informationMessage, BorderLayout.NORTH);

		transcriptMessage = LayoutUtils.configureInvisibleButton("",
				800, 30, GameFonts.BUTTON_FONT);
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
		List<Card> playerHand = matchPanel.currentHand();

		innerPanel.removeAll();

		for(Card c: playerHand)
		{
			innerPanel.add(new CardPanel(this.matchPanel, c, matchController, clickable));
		}
		this.revalidate();
		this.repaint();
	}

	public void changeCardClickability(boolean clickable)
	{
		this.clickable = clickable;
	}

	public void setInfoMsg(UIState uiState)
	{
		String msg = "";
		String playerName = matchController.currentPlayer().name();
		int playerID = matchController.currentPlayer().getPlayerID();

		switch(uiState)
		{
			case CARD, IDLE -> msg = "Spiele eine Karte, "
					+ playerName + "!";
			case COORD -> msg = "Wähle Koordinate(n) auf dem Spielfeld aus, "
					+ playerName + "!";

			case COMPUTING -> msg =  playerName + " (ID " + playerID + ") denkt nach ...";
			case DELAY -> msg = playerName + " (ID " + playerID + ") macht seinen Zug!";
		}
		informationMessage.setText(msg);
	}


	public void setTranscriptMessage(String msg)
	{
		String warning = "";
		String prefix = "";
		if(!msg.isEmpty())
		{
			prefix = "Letzter Spielzug: ";
			warning = "<span style='color:red;'> &nbsp; &nbsp; &nbsp; "
					+ "(Warnung: Zughistorie nach Reset/Save nicht mehr funktionsfähig)</span>";
		}
		transcriptMessage.setText(LayoutUtils.createJLabelText(prefix + msg + warning));
	}




}
