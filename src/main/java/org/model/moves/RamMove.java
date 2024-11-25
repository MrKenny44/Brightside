package org.model.moves;

import org.model.Board;
import org.model.Direction;
import org.util.T2;

public class RamMove  implements Move {

    Direction direction;

    public RamMove(Direction direction) {
        this.direction = direction;
    }

    @Override
    public T2<Board, Boolean> playOn(Board board, int playerID) {
        return board.afterRamming(playerID, direction);
    }

    public Direction getDirection() {
        return direction;
    }
}
