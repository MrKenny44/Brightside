package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;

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
    List<Coordinate> possibleTargets(MoveResolver board, Coordinate playerPosition, int player);
}
