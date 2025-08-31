package org.gui.match;

import org.controller.MatchController;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CenterPanel extends JPanel implements Update
{
	private final List<Update> children = new ArrayList<>();
	private final MatchController matchController;

	CenterPanel(
		Update updateMediator,
		MatchController matchController,
		int boardWidth,
		int boardHeight)
	{
		this.matchController = matchController;

		var boardPanel = new BoardPanel(updateMediator, matchController, boardWidth, boardHeight);
		children.add(boardPanel);

		// Vertical alignment
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

        // Wrapper Panel contains BoardPanel, so that it doesn't fill the entire screen
		JPanel wrapperPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		wrapperPanel.setOpaque(false);
		wrapperPanel.add(boardPanel);

		add(Box.createVerticalGlue()); // Top placeholder for centering
		add(wrapperPanel);             // Insert GridPanel
		add(Box.createVerticalGlue()); // Bottom placeholder for centering
	}

	@Override
	public void updateNavigationPanel()
	{
		Update.updateNavigationPanelForAll(children);
	}

	@Override
	public void updateBoard()
	{
		if(matchController.isGameOver())
		{
			removeAll();
			children.clear();
			setLayout(new BorderLayout());
			StatisticsPanel statisticsPanel = new StatisticsPanel(matchController);
			add(statisticsPanel, BorderLayout.CENTER);
		}

		repaint();
		revalidate();

		Update.updateBoardPanelForAll(children);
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
