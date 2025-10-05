package org.model.moves;

import org.model.board.Coordinate;
import org.model.cards.*;

import java.util.ArrayList;
import java.util.List;

public class BotMoveFactory
{

	public List<IncompleteMove> produce(Card card, List<Coordinate> possibleTargets)
	{
		if (card == null)
		{
			throw new NullPointerException("card is null");
		}

		return switch(card)
		{
			case Hook _,
				 ForwardOne _,
				 ForwardTwo _,
				 Ram _,
				 Maneuver _,
				 Steer _,
				 BroadsideRight _,
				 BroadsideLeft _ -> produceSingleTargetMoves(card, possibleTargets);

			case LayMines _ -> produceLayMinesMoves(card, possibleTargets);
		};
	}

	private List<IncompleteMove> produceSingleTargetMoves(Card c, List<Coordinate> possibleTargets)
	{
		List<IncompleteMove> moveComps = new ArrayList<>();
		for(Coordinate possibleTarget : possibleTargets)
		{
			IncompleteMove move = new IncompleteMove();
			move.chooseCard(c);
			move.setOrUnsetTarget(possibleTarget);
			moveComps.add(move);
		}
		return moveComps;
	}

	private List<IncompleteMove> produceLayMinesMoves(Card c, List<Coordinate> possibleTargets)
	{
		List<IncompleteMove> moveComps = new ArrayList<>();
		for(int i = 0; i < possibleTargets.size()-1; i++)
		{
			for(int j = i + 1; j < possibleTargets.size(); j++)
			{
				IncompleteMove move = new IncompleteMove();
				move.chooseCard(c);
				move.setOrUnsetTarget(possibleTargets.get(i));
				move.setOrUnsetTarget(possibleTargets.get(j));
				moveComps.add(move);
			}
		}
		return moveComps;
	}

}
