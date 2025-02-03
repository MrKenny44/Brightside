package org.model.cards;


import org.model.*;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.Direction;

import java.util.ArrayList;
import java.util.List;

public class ForwardOne  implements Card{

    @Override
    public String identifier() {
        return Card.forwardOne;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        Direction[] dirs = new Direction[]{Direction.FORWARD};
        if(board.canMoveShip(player.getPlayerID(), dirs).isValid())
            possibleTargets.add(new Coordinate(playerPosition.lane(), playerPosition.progress() + 1));
        return possibleTargets;
    }
}

