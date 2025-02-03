package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class Hook  implements Card{

    @Override
    public String identifier() {
        return Card.hook;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress() + 2));//Left1
        possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress() + 3));//Left2
        possibleTargets.add(new Coordinate(playerPosition.lane() + 1, playerPosition.progress() + 2));//Right1
        possibleTargets.add(new Coordinate(playerPosition.lane() + 1, playerPosition.progress() + 3));//Right2
        List<Coordinate> realPossibleTargets = new ArrayList<>();
        for (Coordinate c: possibleTargets) {
            if (board.canHook(player.getPlayerID(), c).isValid()){
                realPossibleTargets.add(c);
            }
        }
        return realPossibleTargets;
    }
}
