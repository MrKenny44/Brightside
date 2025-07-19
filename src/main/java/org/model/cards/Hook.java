package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.moves.HookMove;
import static org.model.board.Direction.*;

import java.util.ArrayList;
import java.util.List;

public non-sealed class Hook implements Card
{

	@Override
	public List<Coordinate> possibleTargets(
			MoveResolver board,
			Coordinate playerPosition,
			int player)
	{
		Coordinate twoAheadOfPlayer = playerPosition.plus(FORWARD).plus(FORWARD);
		Coordinate threeAheadOfPlayer = twoAheadOfPlayer.plus(FORWARD);

		List<Coordinate> possibleTargets = new ArrayList<>();
		possibleTargets.add(twoAheadOfPlayer.plus(LEFT));
		possibleTargets.add(threeAheadOfPlayer.plus(LEFT));
		possibleTargets.add(twoAheadOfPlayer.plus(RIGHT));
		possibleTargets.add(threeAheadOfPlayer.plus(RIGHT));

		List<Coordinate> realPossibleTargets = new ArrayList<>();
		for (Coordinate c: possibleTargets)
		{
			HookMove move = new HookMove(c);
			if (board.canMakeMove(move, player).isValid())
			{
				realPossibleTargets.add(c);
			}
		}

		return realPossibleTargets;
	}
}
