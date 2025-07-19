package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.moves.ForwardMove;
import static org.model.board.Direction.FORWARD;

import java.util.ArrayList;
import java.util.List;

public non-sealed class ForwardTwo  implements Card
{

	@Override
	public List<Coordinate> possibleTargets(
			MoveResolver board,
			Coordinate playerPosition,
			int player)
	{
		List<Coordinate> possibleTargets = new ArrayList<>();
		ForwardMove move = new ForwardMove(2);

		if(board.canMakeMove(move, player).isValid())
		{
			possibleTargets.add(playerPosition.plus(FORWARD).plus(FORWARD));
		}

		return possibleTargets;
	}
}
