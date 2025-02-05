package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.Player;

import java.util.ArrayList;
import java.util.List;

public class LayMines  implements Card{

    @Override
    public String identifier() {
        return Card.layMines;
    }

    @Override
    public List<Coordinate> possibleTargets(Board board, Coordinate playerPosition, Player player) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        for(int i = 1; i <= board.maxLane(); i++){
            Coordinate possible = new Coordinate(i, playerPosition.progress() + 4);
            if(board.canLayMine(player.getPlayerID(), possible).isValid())
                possibleTargets.add(possible);
        }
        return possibleTargets;
    }
}
