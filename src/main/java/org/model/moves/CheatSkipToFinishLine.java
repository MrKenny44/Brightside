package org.model.moves;

import org.model.board.GameBoard;
import org.model.board.MoveResult;

public non-sealed class CheatSkipToFinishLine implements Move
{
	@Override
	public GameBoard playOn(GameBoard board, int playerID)
	{
		return board.skipToFinishLine(playerID);
	}

	@Override
	public String transcribe()
	{
		return "Springt direkt zur Ziellinie.";
	}

	@Override
	public MoveResult canPlayOn(GameBoard board, int playerID)
	{
		return board.canSkipToFinishLine(playerID);
	}
}
