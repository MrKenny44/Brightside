package org.gui.match;

public interface Update
{
	default void updateAll()
	{
		updateBoard();
		updateSouthPanel();
		updateNavigationPanel();
		updateScoreBoard();
	}

	void updateNavigationPanel();

	void updateBoard();

	void updateSouthPanel();

	void updateScoreBoard();
}
