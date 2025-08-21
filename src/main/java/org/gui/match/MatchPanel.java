package org.gui.match;

import org.controller.MatchController;
import org.gui.util.Gallery;
import org.gui.scoreboard.Scoreboard;
import org.gui.util.GameFonts;
import org.gui.windowManager.WindowManager;
import org.model.board.Coordinate;
import org.model.player.Player;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.observer.MatchObserver;
import org.observer.UIState;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MatchPanel extends JPanel implements MatchObserver
{
	private static final int SCOREBOARD_WIDTH = 300;
	private static final int SCOREBOARD_HEIGHT = 100;
	private static final int LOAD_DELAY = 500;

	private static final Gallery gallery = Gallery.galleryInstance();

	private final transient MatchController controller;
	private final transient WindowManager windowManager;

    private transient List<Coordinate> hoverTargets = new ArrayList<>();


	NavigationPanel navPanel;
	BoardPanel boardPanel;
	SouthPanel southPanel;
	Scoreboard scoreboard;
	JPanel centerContainer;

	Timer tileChangeTimer;

	public MatchPanel(
			MatchController controller,
			WindowManager windowManager,
			int boardWidth,
			int boardHeight)
	{
		this.controller = controller;
		this.controller.registerObserver(this);
		this.windowManager = windowManager;

		navPanel = new NavigationPanel(this, controller);
		boardPanel = new BoardPanel(this, controller, boardWidth, boardHeight);
		southPanel = new SouthPanel(this, controller);

		this.setLayout(new BorderLayout());
		scoreboard = new Scoreboard(controller);
		scoreboard.setPreferredSize(new Dimension(gallery.scaleWidth(SCOREBOARD_WIDTH),
				gallery.scaleHeight(SCOREBOARD_HEIGHT)));

		centerContainer = new JPanel();
		// Vertical alignment
		centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
		centerContainer.setOpaque(false);

        // Wrapper Panel contains BoardPanel, so that it doesn't fill the entire screen
		JPanel wrapperPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		wrapperPanel.setOpaque(false);
		wrapperPanel.add(boardPanel);

		centerContainer.add(Box.createVerticalGlue()); // Top placeholder for centering
		centerContainer.add(wrapperPanel);             // Insert GridPanel
		centerContainer.add(Box.createVerticalGlue()); // Bottom placeholder for centering

		this.add(navPanel, BorderLayout.NORTH);
		this.add(centerContainer, BorderLayout.CENTER);
		this.add(southPanel, BorderLayout.SOUTH);
		this.add(scoreboard, BorderLayout.EAST);

		tileChangeTimer = new Timer(LOAD_DELAY, (ActionEvent _) -> this.updateBoardAnimation());
		tileChangeTimer.start();

	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		g.drawImage(gallery.backgrounds.getFirst(), 0, 0, getWidth(), getHeight(), this);
	}

	public Player currentPlayer()
	{
		return this.controller.currentPlayer();
	}

	public List<Coordinate> possibleTargets()
	{
		return this.controller.possibleTargets();
	}

	public Map<Coordinate, Entity> board()
	{
		return this.controller.board();
	}

	public List<Card> currentHand()
	{
		return this.controller.currentHand();
	}

	public List<Coordinate> hoverTargets()
	{
		return this.hoverTargets;
	}

	public WindowManager windowManager()
	{
		return this.windowManager;
	}

	public void chooseCardAndExecuteIfReady(Card card)
	{
		this.controller.chooseCardAndExecuteIfReady(card);
		this.updateAll();
	}

	public void chooseTargetAnsExecuteIfReady(Coordinate target)
	{
		controller.chooseTargetAndExecuteMoveIfReady(target);
		this.updateAll();
	}

	public void resetTurn()
	{
		this.controller.resetTurn();
		this.updateAll();
	}

	public void endTurn()
	{
		this.controller.endTurn();
		this.updateAll();
	}

	public void transcriptToClipboard()
	{
		String transkript = controller.getTranscript();
		if (transkript.isEmpty())
		{
			transkript = "Bitte beenden Sie zuerst den Zug, bevor Sie das Transkript kopieren";
		}
		StringSelection stringSelection = new StringSelection(transkript);
		Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
		clipboard.setContents(stringSelection, null);

		JOptionPane.showMessageDialog(
				this,
				"Das Transkript befindet sich nun in der Zwischenablage",
				"Transkript",
				JOptionPane.INFORMATION_MESSAGE
		);
	}

	public void updateBoardAnimation()
	{
		boardPanel.updateBoardAnimation();
	}

	public void updateAll()
	{
		stopHoveringCard();
		boardPanel.updateBoard();
		southPanel.updateSouthPanel();
		scoreboard.update();

		if(controller.isGameOver())
		{
			gameOver();
		}
	}

	public void gameOver()
	{
		centerContainer.removeAll();
		southPanel.removeAll();
		centerContainer.setLayout(new BorderLayout());
		navPanel.showTranskript();
		JLabel winnerText = new JLabel("Game Over");
		winnerText.setHorizontalAlignment(SwingConstants.CENTER);
		winnerText.setVerticalAlignment(SwingConstants.CENTER);
		winnerText.setFont(gallery.getFont(GameFonts.GAME_OVER_FONT));
		winnerText.setForeground(Color.BLACK);
		centerContainer.add(winnerText, BorderLayout.CENTER);
	}

	@Override
	public void update(UIState uIState)
	{
        toggleGUIElements(controller.currentPlayerIsHuman());
		updateAll();
		southPanel.updateInformationText(uIState, latestTranscriptInput());
		if (uIState == UIState.DELAY)
		{
			delayProcess();
		}
	}

	void toggleGUIElements(boolean grandAccess)
	{
		navPanel.changeButtonClickabillity(grandAccess);
		southPanel.changeCardClickability(grandAccess);
	}

	public String latestTranscriptInput()
	{
		String[] eachLine = controller.getTranscript().split("\n");
		return eachLine[eachLine.length - 1];
	}

	public void stopHoveringCard()
	{
		if(!hoverTargets().isEmpty())
		{
			this.hoverTargets.clear();
			boardPanel.updateBoard();
		}
	}

	public void hoverCard(Card card)
	{
		var chosenCard = controller.chosenCard();

		if(chosenCard.filter(chosen -> !chosen.equals(card)).isPresent())
		{
			controller.resetOngoingMove();
			hoverTargets.clear();
		}

		this.hoverTargets = controller.possibleTargetsForCard(card);
		boardPanel.updateBoard();
	}
}
