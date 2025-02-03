package org.model.moves;

import org.model.board.Board;
import org.model.board.Direction;

public class BroadsideMove  implements Move {

    Direction direction;

    public BroadsideMove(Direction direction) {
        this.direction = direction;
    }

    @Override
    public Board playOn(Board board, int playerID)
    {
        return board.shoot(playerID, direction);
    }

    public Direction getDirection() {
        return direction;
    }
}
