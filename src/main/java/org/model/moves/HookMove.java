package org.model.moves;

import org.model.Board;
import org.model.Coordinate;
import org.util.T2;

public class HookMove  implements Move {

    Coordinate target;

    public HookMove(Coordinate target) {
        this.target = target;
    }

    @Override
    public Board playOn(Board board, int playerID) {
        return board.hook(playerID, target);
    }

    public Coordinate getTarget() {
        return target;
    }
}
