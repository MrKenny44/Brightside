package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.Player;

import java.util.List;

public interface Card {

    String broadsideLeft = "broadsideLeft";
    String broadsideRight = "broadsideRight";
    String ram = "ram";
    String maneuver = "maneuver";
    String hook = "hook";
    String steer = "steer";
    String forwardOne = "forwardOne";
    String forwardTwo = "forwardTwo";
    String layMines = "layMines";



    List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player);

    String identifier();

}
