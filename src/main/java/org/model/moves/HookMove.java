package org.model.moves;

import org.model.board.GameBoard;
import org.model.board.Coordinate;
import org.model.board.MoveResult;


public non-sealed class HookMove implements Move
{

	Coordinate target;

	public HookMove(Coordinate target)
	{
		this.target = target;
	}

	@Override
	public GameBoard playOn(GameBoard board, int playerID)
	{
		return board.hook(playerID, target);
	}

	@Override
	public MoveResult canPlayOn(GameBoard board, int playerID)
	{
		return board.canHook(playerID, target);
	}

	@Override
	public String transcribe()
	{
		return "Haken werfen auf %s".formatted(target.transcribe());
	}


	public Coordinate getTarget()
	{
		return target;
	}

}
