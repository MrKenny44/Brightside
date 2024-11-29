package org.model.moves;

import org.model.Board;
import org.model.Direction;
import org.util.T2;

public class SteerMove implements Move {

    Direction direction;

    public SteerMove(Direction direction) {
        this.direction = direction;
    }

    @Override
    public T2<Board, Boolean> playOn(Board board, int playerID) {
        return board.afterMoving(playerID, direction);
    }

    public Direction getDirection() {
        return direction;
    }
}
