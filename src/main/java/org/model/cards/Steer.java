package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.MoveResolver;
import org.model.moves.SteerMove;

import java.util.ArrayList;
import java.util.List;

public non-sealed class Steer implements Card
{

	@Override
	public List<Coordinate> possibleTargets(
			MoveResolver board,
			Coordinate playerPosition,
			int player)
	{
		List<Coordinate> possibleTargets = new ArrayList<>();
		Coordinate forwardRight = playerPosition.plus(Direction.FORWARD).plus(Direction.RIGHT);
		SteerMove steerRight = new SteerMove(forwardRight);
		Coordinate forwardLeft = playerPosition.plus(Direction.FORWARD).plus(Direction.LEFT);
		SteerMove steerLeft = new SteerMove(forwardLeft);

		if(board.canMakeMove(steerRight, player).isValid())
		{
			possibleTargets.add(forwardRight);
		}

		if(board.canMakeMove(steerLeft, player).isValid())
		{
			possibleTargets.add(forwardLeft);
		}

		return possibleTargets;
	}
}
