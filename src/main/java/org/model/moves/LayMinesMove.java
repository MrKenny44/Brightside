package org.model.moves;

import org.model.Board;
import org.model.Coordinate;
import org.util.T2;

public class LayMinesMove  implements Move {

    Coordinate[] targets;

    public LayMinesMove(Coordinate[] targets) {
        this.targets = targets;
    }


    @Override
    public T2<Board, Boolean> playOn(Board board, int playerID) {
        return board.afterLayingMines(playerID, targets);
    }

    public Coordinate[] getTargets() {
        return targets;
    }
}
