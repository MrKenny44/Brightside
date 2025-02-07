package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.matchConfig.Player;

import java.util.List;

public interface Card {

    List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player);

}
