package org.model.moves;

import org.model.board.Board;
import org.model.board.MoveResult;

non-sealed public class CheatSkipToFinishLine implements Move
{
	@Override
	public Board playOn(Board board, int playerID)
	{
		return board.skipToFinishLine(playerID);
	}

	@Override
	public String transcribe()
	{
		return "Springt direkt zur Ziellinie.";
	}

	@Override
	public MoveResult canPlayOn(Board board, int playerID)
	{
		return board.canSkipToFinishLine(playerID);
	}
}
