package org.gui.match;

public interface Update
{
	default void updateAll()
	{
		updateBoard();
		updateSouthPanel();
		updateScoreBoard();
	}

	void updateBoard();

	void updateSouthPanel();

	void updateScoreBoard();
}
