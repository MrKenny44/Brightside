package org.model.moves;

import org.model.Board;
import org.model.Direction;
import org.util.T2;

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
