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
    public T2<Board, Boolean> playOn(Board board, int playerID) {
        return board.afterHook(playerID, target);
    }

    public Coordinate getTarget() {
        return target;
    }
}
