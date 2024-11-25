package org.model.moves;

import org.model.Board;
import org.model.Direction;
import org.util.T2;

public class ManeuverMove  implements Move {

    Direction direction;

    public ManeuverMove(Direction direction) {
        this.direction = direction;
    }

    @Override
    public T2<Board, Boolean> playOn(Board board, int playerID) {
        return board.afterManeuvering(playerID, direction);
    }

    public Direction getDirection() {
        return direction;
    }
}
