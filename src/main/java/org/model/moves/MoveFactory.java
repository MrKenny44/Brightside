package org.model.moves;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;

/**
 * <p>MoveFactory erstellt auf Grundlage von ausgespielten Karten einen dazugehörigen Spielzug ({@link Move}).</p>
 *
 * <p>Dazu verwendet die Klasse das <strong>Factory Entwurfsmuster</strong>. Dabei wird eine Karte an die Factory übergeben,
 * wodurch die Factory einen konkreten Move produziert.</p>
 *
 * <p>In dieser Variante werden Felder, die vom Spieler als Bewegungs-, oder Angriffsziel ausgewählt wurden an den passenden Move
 * übergeben oder eine Richtung mitgegeben, die von der Spielfigur angesteuert werden soll.</p>
 */
public class MoveFactory
{

	/**
	 * Produziert die Spielzüge.
	 * @param card Ausgespielte Karte.
	 * @param targets Felder, auf die mit den Moves Aktionen ausgeführt werden sollen.
	 * @return Zu einer Karte zugeöriger Spielzug.
	 */
	public Move produceMove(Card card, Coordinate[] targets)
	{
		if (card == null)
		{
			throw new NullPointerException("card is null");
		}

		return switch(card)
		{
			case Hook h -> new HookMove(targets[0]);

			case ForwardOne fo -> new ForwardMove(1);

			case ForwardTwo ft -> new ForwardMove(2);

			case Ram r -> new RamMove(targets[0]);

			case Maneuver m -> new ManeuverMove(targets[0]);

			case Steer s -> new SteerMove(targets[0]);

			case BroadsideRight br -> new BroadsideMove(Direction.RIGHT);

			case BroadsideLeft bl -> new BroadsideMove(Direction.LEFT);

			case LayMines l -> new LayMinesMove(targets);

			default -> throw new RuntimeException("Unknown Card.");
		};
	}

}
