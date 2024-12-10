package org.model.cards;

import org.model.Coordinate;
import org.model.Board;
import org.model.Player;

import java.util.List;

public interface Card {

    List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player);

    String identifier();

}
