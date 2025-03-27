package org.model.model.player.strategy.moveTree;

import org.junit.jupiter.api.BeforeEach;
import org.model.board.Coordinate;
import org.model.moves.*;

import java.util.ArrayList;
import java.util.List;

public class MoveTreeTest {

    List<Move> moves;

    @BeforeEach
    public void setUp() {
        moves = new ArrayList<>();
        moves.add(new ForwardMove(1));
        moves.add(new RamMove(new Coordinate(2,1)));
        moves.add(new SteerMove(new Coordinate(4,1)));
    }

    

}
