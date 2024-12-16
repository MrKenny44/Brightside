package org.model.cards;

import org.model.Coordinate;
import org.model.Board;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class Maneuver  implements Card{

    @Override
    public String identifier() {
        return Card.maneuver;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        Coordinate possible = new Coordinate(playerPosition.lane(), playerPosition.progress() + 2);
        if(board.canManeuverShip(player.getPlayerID(),possible).isValid())
            possibleTargets.add(possible);
        return possibleTargets;
    }
}
