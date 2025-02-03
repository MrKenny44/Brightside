package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class Ram  implements Card{

    @Override
    public String identifier() {
        return Card.ram;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        possibleTargets.add(new Coordinate(playerPosition.lane(), playerPosition.progress() + 1));//Up
        possibleTargets.add(new Coordinate(playerPosition.lane() + 1, playerPosition.progress() + 1));//RightUp
        possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress() + 1));//LeftUp
        possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress()));//Left
        possibleTargets.add(new Coordinate(playerPosition.lane() + 1, playerPosition.progress()));//Right
        possibleTargets.add(new Coordinate(playerPosition.lane() + 1, playerPosition.progress() - 1));//RightDown
        possibleTargets.add(new Coordinate(playerPosition.lane() - 1, playerPosition.progress() - 1));//LeftDown
        possibleTargets.add(new Coordinate(playerPosition.lane(), playerPosition.progress() - 1));//Down
        List<Coordinate> realPossibleTargets = new ArrayList<>();
        for (Coordinate c: possibleTargets) {
            if (board.canRam(player.getPlayerID(), c).isValid()){
                realPossibleTargets.add(c);
            }
        }
        return realPossibleTargets;
    }
}
