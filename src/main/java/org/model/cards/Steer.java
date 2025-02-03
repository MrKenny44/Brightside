package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class Steer  implements Card {

    @Override
    public String identifier() {
        return Card.steer;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        Coordinate right = new Coordinate(playerPosition.lane() + 1, playerPosition.progress() + 1);
        Coordinate left = new Coordinate(playerPosition.lane() - 1, playerPosition.progress() + 1);
        if(board.canSteerShip(player.getPlayerID(), right).isValid()) {
            possibleTargets.add(right);
        }
        if(board.canSteerShip(player.getPlayerID(), left).isValid()) {
            possibleTargets.add(left);
        }
        return possibleTargets;
    }
}
