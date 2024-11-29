package org.model.moves;

import org.model.Board;
import org.model.Direction;
import org.util.T2;

import java.util.Arrays;

public class ForwardMove  implements Move {

    Direction[] directions;

    public ForwardMove(int howMany) {
        directions = new Direction[howMany];
        Arrays.fill(directions, Direction.FORWARD);
    }

    @Override
    public Board playOn(Board board, int playerID) {
        return board.moveShip(playerID, directions);
    }

    public Direction[] getDirections() {
        return directions;
    }
}
