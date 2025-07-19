package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.MoveResolver;
import org.model.moves.RamMove;

import java.util.ArrayList;
import java.util.List;

public non-sealed class Ram  implements Card
{

	@Override
	public List<Coordinate> possibleTargets(
			MoveResolver board,
			Coordinate playerPosition,
			int player)
	{
		List<Coordinate> possibleTargets = new ArrayList<>();

		for(Direction dir : Direction.values())
		{
			possibleTargets.add(playerPosition.plus(dir));
		}

		List<Coordinate> realPossibleTargets = new ArrayList<>();
		for (Coordinate c: possibleTargets)
		{
			RamMove move = new RamMove(c);
			if (board.canMakeMove(move, player).isValid())
			{
				realPossibleTargets.add(c);
			}
		}

		return realPossibleTargets;
	}
}
