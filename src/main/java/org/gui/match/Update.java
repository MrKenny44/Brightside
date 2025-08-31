package org.gui.match;

import java.util.List;

public interface Update
{
	default void updateAll()
	{
		updateBoard();
		updateSouthPanel();
		updateNavigationPanel();
		updateScoreboard();
	}

	void updateNavigationPanel();

	void updateBoard();

	void updateSouthPanel();

	void updateScoreboard();

	static void updateNavigationPanelForAll(List<Update> children)
	{
		for(var child : children)
		{
			child.updateNavigationPanel();
		}
	}

	static void updateBoardPanelForAll(List<Update> children)
	{
		for(var child : children)
		{
			child.updateBoard();
		}
	}

	static void updateSouthPanelForAll(List<Update> children)
	{
		for(var child : children)
		{
			child.updateSouthPanel();
		}
	}

	static void updateScoreboardForAll(List<Update> children)
	{
		for(var child : children)
		{
			child.updateScoreboard();
		}
	}
}
