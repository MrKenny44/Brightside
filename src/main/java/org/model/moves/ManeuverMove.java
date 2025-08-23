package org.model.moves;

import org.model.board.GameBoard;
import org.model.board.Coordinate;
import org.model.board.MoveResult;

public non-sealed class ManeuverMove  implements Move
{

	Coordinate target;

	public ManeuverMove(Coordinate target)
	{
		this.target = target;
	}

	@Override
	public GameBoard playOn(GameBoard board, int playerID)
	{


		return board.maneuverShip(playerID, target);
	}

	@Override
	public MoveResult canPlayOn(GameBoard board, int playerID)
	{
		return board.canManeuverShip(playerID, target);
	}

	@Override
	public String transcribe()
	{
		return "Manövrieren nach %s".formatted(target.transcribe());
	}

	public Coordinate getTarget()
	{
		return target;
	}
}
