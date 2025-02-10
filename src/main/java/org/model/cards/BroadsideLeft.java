package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.board.Direction;
import org.model.matchConfig.Player;

import java.util.ArrayList;
import java.util.List;

public class BroadsideLeft implements Card{


    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, int player)
    {
        List<Coordinate> possibleTargets = new ArrayList<>();
        Direction dir = Direction.LEFT;
        if(board.canShoot(player, dir).isValid())
            possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress()));
        return possibleTargets;
    }


}
