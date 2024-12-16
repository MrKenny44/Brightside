package org.model.cards;

import org.model.Coordinate;
import org.model.Board;
import org.model.Direction;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class ForwardTwo  implements Card{

    @Override
    public String identifier() {
        return Card.forwardTwo;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        Direction[] dirs = new Direction[]{Direction.FORWARD, Direction.FORWARD};
        if(board.canMoveShip(player.getPlayerID(), dirs).isValid())
            possibleTargets.add(new Coordinate(playerPosition.lane(), playerPosition.progress() + 2));
        return possibleTargets;
    }
}
