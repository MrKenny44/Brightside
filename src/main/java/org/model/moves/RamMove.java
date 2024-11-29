package org.model.moves;

import org.model.Board;
import org.model.Coordinate;
import org.model.Direction;
import org.util.T2;

public class RamMove  implements Move {

    Coordinate target;

    public RamMove(Coordinate target) {
        this.target = target;
    }

    @Override
    public Board playOn(Board board, int playerID) {
        return board.ram(playerID, target);
    }

    public Coordinate getCoordinate() {
        return target;
    }
}
