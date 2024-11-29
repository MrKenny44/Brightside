package org.model.moves;

import org.model.Board;
import org.model.Coordinate;
import org.model.Direction;
import org.util.T2;

public class ManeuverMove  implements Move {

    Coordinate target;

    public ManeuverMove(Coordinate target) {
        this.target = target;
    }

    @Override
    public Board playOn(Board board, int playerID) {
        return board.maneuverShip(playerID, target);
    }

    public Coordinate getTarget() {
        return target;
    }
}
