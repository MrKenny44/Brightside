package org.model.moves;

import org.model.Board;
import org.model.Direction;
import org.util.T2;

import java.util.Arrays;
import java.util.List;

public class ForwardMove  implements Move {

    Direction[] directions;

    public ForwardMove(int howMany) {
        directions = new Direction[howMany];
        Arrays.fill(directions, Direction.FORWARD);
    }

    @Override
    public T2<Board, Boolean> playOn(Board board, int playerID) {
        return board.afterMoving(playerID, directions);
    }

    public Direction[] getDirections() {
        return directions;
    }
}
