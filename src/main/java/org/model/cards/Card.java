package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;

import java.util.List;

public sealed interface Card
    permits BroadsideLeft,
        BroadsideRight,
        ForwardOne,
        ForwardTwo,
        Hook,
        LayMines,
        Maneuver,
        Ram,
        Steer
{
    List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, int player);

    default boolean isSameCardAs(Card other)
	{
		return this.getClass().equals(other.getClass());
	}
}
