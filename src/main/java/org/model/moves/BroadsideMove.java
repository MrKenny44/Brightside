package org.model.moves;

import org.model.board.*;

public non-sealed class BroadsideMove implements Move
{

	Direction direction;

	public BroadsideMove(Direction direction)
	{
		this.direction = direction;
	}

	@Override
	public GameBoard playOn(GameBoard board, int playerID)
	{
		return board.shoot(playerID, direction);
	}

	@Override
	public MoveResult canPlayOn(GameBoard board, int playerID)
	{
		return board.canShoot();
	}

	@Override
	public String transcribe()
	{
		return "Breitseite nach %s".formatted(direction.transcribe());
	}

	public Direction getDirection()
	{
		return direction;
	}

	public Coordinate getTarget(Coordinate start, Board board)
	{
		Coordinate target = start;
		do
		{
			target = direction.appliedTo(target);
		}
		while(target.isInBounds(board.maxLane(), board.maxProgress())
			&& board.shipAt(target).isEmpty());

		return target;
	}
}
