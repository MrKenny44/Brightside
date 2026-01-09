package org.model.moves;

import org.de_serialization.DeSerializer;
import org.model.board.Coordinate;
import org.model.cards.*;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>BotMoveFactory erstellt auf Grundlage von Handkarten, alle möglichen Spielzüge, die
 * auf Grundlage der verfügbaren Zielkoordinaten aus spielbar sind (in Form von
 * {@link IncompleteMove}).</p>
 *
 * <p>Dazu verwendet die Klasse das <strong>Factory Entwurfsmuster</strong>. Dabei wird eine Karte
 * an die Factory übergeben, wodurch die Factory alle möglichen Spielzüge produziert.</p>
 *
 */
public class BotMoveFactory
{
	/**
	 * Produziert aus Karten und zugehörigen möglichen Zielfeldern alle denkbaren Züge.

	 * @param card Handkarte.
	 * @param possibleTargets Liste aus allen Feldern,
	 *                        auf die mit den Moves Aktionen ausgeführt werden können.
	 * @return Liste von Spielzugkomponenten, mit denen alle Spielzüge der zugehörigen Karte
	 * ausgespielt werden können.
	 */
	public static List<IncompleteMove> produce(Card card, List<Coordinate> possibleTargets)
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

	private static List<IncompleteMove> produceSingleTargetMoves(Card c,
																 List<Coordinate> possibleTargets)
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

	private static List<IncompleteMove> produceLayMinesMoves(Card c,
															 List<Coordinate> possibleTargets)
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
