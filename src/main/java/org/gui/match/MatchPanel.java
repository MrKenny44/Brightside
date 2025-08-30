package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.scoreboard.Scoreboard;
import org.gui.windowManager.WindowManager;
import org.observer.MatchObserver;
import org.observer.UIState;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MatchPanel extends JPanel implements MatchObserver, Update
{
	private static final int SCOREBOARD_WIDTH = 300;
	private static final int SCOREBOARD_HEIGHT = 100;
	private static final int LOAD_DELAY = 500;

	private static final Gallery gallery = Gallery.galleryInstance();

	private final transient MatchController controller;

	private final List<Update> children = new ArrayList<>();

	private final BoardPanel boardPanel;
	private final SouthPanel southPanel;
	private final Scoreboard scoreboard;
	private final JPanel centerContainer;

	Timer tileChangeTimer;

	public MatchPanel(
			MatchController controller,
			WindowManager windowManager,
			int boardWidth,
			int boardHeight)
	{
		this.controller = controller;
		this.controller.registerObserver(this);

		NavigationPanel navPanel = new NavigationPanel(this, controller, windowManager);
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

		children.add(navPanel);
		children.add(boardPanel);
		children.add(southPanel);

		tileChangeTimer = new Timer(LOAD_DELAY, (ActionEvent _) -> this.animateBoard());
		tileChangeTimer.start();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		g.drawImage(gallery.backgrounds.getFirst(), 0, 0, getWidth(), getHeight(), this);
	}

	public void animateBoard()
	{
		boardPanel.animateFrame();
	}

	@Override
	public void updateAll()
	{
		boardPanel.updateBoard();
		southPanel.updateSouthPanel();
		scoreboard.updateScoreBoard();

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
		this.remove(scoreboard);
		StatisticsPanel statisticsPanel = new StatisticsPanel(controller);
		centerContainer.add(statisticsPanel, BorderLayout.CENTER);
		this.revalidate();
		this.repaint();
	}

	@Override
	public void update(UIState uiState)
	{
        toggleGUIElements(controller.currentPlayerIsHuman());
		updateAll();
		southPanel.updateInformationText(uiState, latestTranscriptInput());
		if (uiState == UIState.BOT_IS_DELAYING_MOVE)
		{
			delayProcess();
		}
	}

	private void toggleGUIElements(boolean grandAccess)
	{
		southPanel.changeCardClickability(grandAccess);
	}

	private String latestTranscriptInput()
	{
		String[] eachLine = controller.getTranscript().split("\n");
		return eachLine[eachLine.length - 1];
	}

	public void updateBoard()
	{
		for(var child : children)
		{
			child.updateBoard();
		}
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
	public void updateSouthPanel()
	{
		southPanel.updateSouthPanel();
	}

	@Override
	public void updateScoreBoard()
	{
		scoreboard.updateScoreBoard();
	}
}
