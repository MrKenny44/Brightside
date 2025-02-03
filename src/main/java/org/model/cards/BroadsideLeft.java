package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.board.Direction;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class BroadsideLeft implements Card{

    @Override
    public String identifier() {
        return Card.broadsideLeft;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        Direction dir = Direction.LEFT;
        if(board.canShoot(player.getPlayerID(), dir).isValid())
            possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress()));
        return possibleTargets;
    }


}
