package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.Board;
import org.model.moves.RamMove;

import java.util.ArrayList;
import java.util.List;

public non-sealed class Ram  implements Card
{

	@Override
	public List<Coordinate> possibleTargets(
			Board board,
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
