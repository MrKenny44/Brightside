package org.gui.match;

import org.controller.MatchController;
import org.gui.assets.Gallery;
import org.gui.scoreboard.Scoreboard;
import org.gui.windowing.WindowManager;

import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;

public class MatchPanel extends JPanel implements Update
{
	private static final Gallery gallery = Gallery.galleryInstance();
	private final transient MatchController controller;
	private final Scoreboard scoreboard;
	private final List<Update> children = new ArrayList<>();

	private static final int UPDATE_FPS = 30;
	private static final int UPDATE_INTERVAL_MS = 1_000 / UPDATE_FPS;

	public MatchPanel(MatchController matchController, WindowManager windowManager)
	{
		this.controller = matchController;

		var navPanel = new NavigationPanel(this, matchController, windowManager);
		var southPanel = new SouthPanel(this, matchController);
		var boardPanel = new BoardPanel(this, matchController);
		var centerPanel = new CenterPanel(matchController, boardPanel);
		scoreboard = new Scoreboard(matchController);

		setLayout(new BorderLayout());

		add(navPanel, BorderLayout.NORTH);
		add(centerPanel, BorderLayout.CENTER);
		add(southPanel, BorderLayout.SOUTH);
		add(scoreboard, BorderLayout.EAST);

		children.add(navPanel);
		children.add(centerPanel);
		children.add(southPanel);
		children.add(scoreboard);

		updateAll();

		new Timer(UPDATE_INTERVAL_MS, _ -> updateAll()).start();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		g.drawImage(gallery.backgrounds.getFirst(), 0, 0, getWidth(), getHeight(), this);
	}

	@Override
	public void updateAll()
	{
		if(controller.isMatchOver())
		{
			remove(scoreboard);
			children.remove(scoreboard);

			revalidate();
			repaint();
		}

		updateNavigationPanel();
		updateBoard();
		updateSouthPanel();
		updateScoreboard();
	}

	@Override
	public void updateBoard()
	{
		controller.refreshBots();
		Update.updateBoardPanelForAll(children);
	}

	@Override
	public void updateNavigationPanel()
	{
		controller.refreshBots();
		Update.updateNavigationPanelForAll(children);
	}

	@Override
	public void updateSouthPanel()
	{
		controller.refreshBots();
		Update.updateSouthPanelForAll(children);
	}

	@Override
	public void updateScoreboard()
	{
		controller.refreshBots();
		Update.updateScoreboardForAll(children);
	}
}
