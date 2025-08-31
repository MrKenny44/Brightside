package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.scoreboard.Scoreboard;
import org.gui.windowManager.WindowManager;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MatchPanel extends JPanel implements Update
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

	Timer tileChangeTimer;

	public MatchPanel(
			MatchController controller,
			WindowManager windowManager,
			int boardWidth,
			int boardHeight)
	{
		this.controller = controller;

		var navPanel = new NavigationPanel(this, controller, windowManager);
		boardPanel = new BoardPanel(this, controller, boardWidth, boardHeight);
		southPanel = new SouthPanel(this, controller);

		this.setLayout(new BorderLayout());
		scoreboard = new Scoreboard(controller);
		scoreboard.setPreferredSize(new Dimension(gallery.scaleWidth(SCOREBOARD_WIDTH),
				gallery.scaleHeight(SCOREBOARD_HEIGHT)));


		var centerPanel = new CenterPanel(this, controller, boardWidth, boardHeight);

		this.add(navPanel, BorderLayout.NORTH);
		this.add(centerPanel, BorderLayout.CENTER);
		this.add(southPanel, BorderLayout.SOUTH);
		this.add(scoreboard, BorderLayout.EAST);

		children.add(navPanel);
		children.add(centerPanel);
		children.add(boardPanel);
		children.add(southPanel);
		children.add(scoreboard);

		tileChangeTimer = new Timer(LOAD_DELAY, (ActionEvent _) -> this.animateBoard());
		tileChangeTimer.start();

		updateAll();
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
		updateNavigationPanel();
		updateBoard();
		updateSouthPanel();
		updateScoreboard();

		if(controller.isGameOver())
		{
			gameOver();
		}
	}

	public void gameOver()
	{
		southPanel.removeAll();
		remove(scoreboard);

		revalidate();
		repaint();
	}

	public void updateBoard()
	{
		Update.updateBoardPanelForAll(children);
	}

	@Override
	public void updateNavigationPanel()
	{
		Update.updateNavigationPanelForAll(children);
	}

	@Override
	public void updateSouthPanel()
	{
		Update.updateSouthPanelForAll(children);
	}

	@Override
	public void updateScoreboard()
	{
		Update.updateScoreboardForAll(children);
	}
}
