package org.model.model.moves;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;
import org.model.moves.*;

import static org.junit.jupiter.api.Assertions.*;

class MoveFactoryTest {

    private MoveFactory moveFactory;

    @BeforeEach
    void setUp() {
        moveFactory = new MoveFactory();
    }

    @Test
    void test_create_hook_move() {
        Coordinate target = new Coordinate(2, 3);
        Move move = moveFactory.produceMove(new Hook(), new Coordinate[]{target});
        assertInstanceOf(HookMove.class, move);
        assertEquals(target, ((HookMove) move).getTarget());
    }

    @Test
    void test_create_forwardOne_move() {
        Move move = moveFactory.produceMove(new ForwardOne(), null);
        assertInstanceOf(ForwardMove.class, move);
        assertEquals(Direction.FORWARD, ((ForwardMove) move).getDirections()[0]);
        assertEquals(1, ((ForwardMove) move).getDirections().length);
    }

    @Test
    void test_create_ForwardTwo_move() {
        Move move = moveFactory.produceMove(new ForwardTwo(), null);
        assertInstanceOf(ForwardMove.class, move);
        assertEquals(Direction.FORWARD, ((ForwardMove) move).getDirections()[0]);
        assertEquals(Direction.FORWARD, ((ForwardMove) move).getDirections()[1]);
        assertEquals(2, ((ForwardMove) move).getDirections().length);
    }

    @Test
    void test_create_RamMove() {
        Coordinate target = new Coordinate(1, 1);
        Move move = moveFactory.produceMove(new Ram(), new Coordinate[]{target});

        assertInstanceOf(RamMove.class, move);
        assertEquals(new Coordinate(1, 1),((RamMove)move).getTarget());
    }

    @Test
    void test_create_ManeuverMove() {
        Coordinate target = new Coordinate(1, 3);
        Move move = moveFactory.produceMove(new Maneuver(), new Coordinate[]{target});

        assertInstanceOf(ManeuverMove.class, move);
        assertEquals(target, ((ManeuverMove) move).getTarget());
    }

    @Test
    void test_create_SteerMoveRight() {
        Coordinate target = new Coordinate(1, 1);
        Move move = moveFactory.produceMove(new Steer(), new Coordinate[]{target});
        assertInstanceOf(SteerMove.class, move);
        assertEquals(target, ((SteerMove) move).getTarget());
    }
    @Test
    void test_createSteerMoveLeft() {
        Coordinate target = new Coordinate(0, 1);
        Move move = moveFactory.produceMove(new Steer(), new Coordinate[]{target});
        assertInstanceOf(SteerMove.class, move);
        assertEquals(target, ((SteerMove) move).getTarget());
    }

    @Test
    void test_create_BroadsideMoveLeft() {
        Move move = moveFactory.produceMove(new BroadsideLeft(), null);
        assertInstanceOf(BroadsideMove.class, move);
        assertEquals(Direction.LEFT, ((BroadsideMove) move).getDirection());
    }

    @Test
    void test_create_BroadsideMoveRight() {
        Move move = moveFactory.produceMove(new BroadsideRight(), null);
        assertInstanceOf(BroadsideMove.class, move);
        assertEquals(Direction.RIGHT, ((BroadsideMove) move).getDirection());
    }

    @Test
    void test_create_LayMinesMove() {
        Coordinate[] targets = {new Coordinate(1, 4), new Coordinate(2, 4)};
        Move move = moveFactory.produceMove(new LayMines(), targets);

        assertInstanceOf(LayMinesMove.class, move);
        assertArrayEquals(targets, ((LayMinesMove) move).getTargets());
    }

    @Test
    void test_null_card_throws_exception() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            moveFactory.produceMove(null, null);
        });
        assertEquals("card is null", exception.getMessage());
    }


}
