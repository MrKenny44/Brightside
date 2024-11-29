package org.model.moves;

import org.model.Board;
import org.model.Coordinate;
import org.model.Direction;
import org.util.T2;

public class SteerMove implements Move {

    Coordinate target;

    public SteerMove(Coordinate target) {
        this.target = target;
    }

    @Override
    public Board playOn(Board board, int playerID) {
        return board.steerShip(playerID, target);
    }

    public Coordinate getCoordinate() {
        return target;
    }
}
