package org.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.model.moves.*;

import static org.junit.jupiter.api.Assertions.*;

class MoveFactoryTest {
    /*
    private MoveFactory moveFactory;

    @BeforeEach
    void setUp() {
        moveFactory = new MoveFactory();
    }

    @Test
    @DisplayName("Create HookMove")
    void testCreateHookMove() {
        Coordinate target = new Coordinate(2, 3);
        Move move = moveFactory.makeMove(Card.HOOK, new Coordinate[]{target}, null);
        assertInstanceOf(HookMove.class, move, "Move should be an instance of HookMove");
        assertEquals(target, ((HookMove) move).getTarget(), "Target should be the same as provided");
    }

    @Test
    @DisplayName("Create ForwardOneMove")
    void testCreateForwardOneMove() {
        Move move = moveFactory.makeMove(Card.FORWARD_ONE, null, null);
        assertInstanceOf(ForwardMove.class, move, "Move should be an instance of ForwardMove");
        assertEquals(Direction.FORWARD, ((ForwardMove) move).getDirections()[0], "Move distance should be FORWARD_ONE");
        assertEquals(1, ((ForwardMove) move).getDirections().length, "Move should have one direction");
    }

    @Test
    @DisplayName("Create ForwardTwoMove")
    void testCreateForwardTwoMove() {
        Move move = moveFactory.makeMove(Card.FORWARD_TWO, null, null);
        assertInstanceOf(ForwardMove.class, move, "Move should be an instance of ForwardMove");
        assertEquals(Direction.FORWARD, ((ForwardMove) move).getDirections()[0], "First Move distance should be FORWARD_ONE");
        assertEquals(Direction.FORWARD, ((ForwardMove) move).getDirections()[1], "Second Move distance should be FORWARD_ONE");
        assertEquals(2, ((ForwardMove) move).getDirections().length, "Move should have two directions");
    }

    @Test
    @DisplayName("Create RamMove")
    void testCreateRamMove() {
        Coordinate position = new Coordinate(0, 0);
        Coordinate target = new Coordinate(1, 1);
        Move move = moveFactory.makeMove(Card.RAM, new Coordinate[]{target}, position);

        assertInstanceOf(RamMove.class, move, "Move should be an instance of RamMove");
        assertEquals(Direction.FORWARD_RIGHT, ((RamMove) move).getDirection(), "Direction should be FORWARD_RIGHT");
    }
    //TODO: Alle Richtungen

    @Test
    @DisplayName("Create ManeuverMove")
    void testCreateManeuverMove() {
        Move move = moveFactory.makeMove(Card.MANEUVER, null, null);

        assertInstanceOf(ManeuverMove.class, move, "Move should be an instance of ManeuverMove");
        assertEquals(Direction.FORWARD, ((ManeuverMove) move).getDirection(), "Direction should be FORWARD");
    }

    @Test
    @DisplayName("Create SteerMove-Right")
    void testCreateSteerMoveRight() {
        Coordinate position = new Coordinate(0, 0);
        Coordinate target = new Coordinate(1, 1);
        Move move = moveFactory.makeMove(Card.STEER, new Coordinate[]{target}, position);
        assertInstanceOf(SteerMove.class, move, "Move should be an instance of SteerMove");
        assertEquals(Direction.FORWARD_RIGHT, ((SteerMove) move).getDirection(), "Direction should be FORWARD_RIGHT");
    }
    @Test
    @DisplayName("Create SteerMove-Left")
    void testCreateSteerMoveLeft() {
        Coordinate position = new Coordinate(1, 0);
        Coordinate target = new Coordinate(0, 1);
        Move move = moveFactory.makeMove(Card.STEER, new Coordinate[]{target}, position);
        assertInstanceOf(SteerMove.class, move, "Move should be an instance of SteerMove");
        assertEquals(Direction.FORWARD_LEFT, ((SteerMove) move).getDirection(), "Direction should be FORWARD_LEFT");
    }

    @Test
    @DisplayName("Create BroadsideMove-Left")
    void testCreateBroadsideMoveLeft() {
        Move move = moveFactory.makeMove(Card.BROADSIDE_LEFT, null, null);
        assertInstanceOf(BroadsideMove.class, move, "Move should be an instance of BroadsideMove");
        assertEquals(Direction.LEFT, ((BroadsideMove) move).getDirection(), "Direction should be LEFT");
    }

    @Test
    @DisplayName("Create BroadsideMove-Right")
    void testCreateBroadsideMoveRight() {
        Move move = moveFactory.makeMove(Card.BROADSIDE_RIGHT, null, null);
        assertInstanceOf(BroadsideMove.class, move, "Move should be an instance of BroadsideMove");
        assertEquals(Direction.RIGHT, ((BroadsideMove) move).getDirection(), "Direction should be RIGHT");
    }

    @Test
    @DisplayName("Create LayMinesMove")
    void testCreateLayMinesMove() {
        Coordinate[] targets = {new Coordinate(1, 4), new Coordinate(2, 4)};
        Move move = moveFactory.makeMove(Card.LAY_MINES, targets, null);

        assertInstanceOf(LayMinesMove.class, move, "Move should be an instance of LayMinesMove");
        assertArrayEquals(targets, ((LayMinesMove) move).getTargets(), "Targets should match the provided array");
    }

    @Test
    @DisplayName("Null as Card should throw exception")
    void testNullCardThrowsException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            moveFactory.makeMove(null, null, null);
        }, "Making a move with no card should throw RuntimeException");

        assertEquals("card is null", exception.getMessage(), "Exception message should indicate unknown card");
    }

    @Test
    @DisplayName("Compute direction between coordinates")
    void testComputeVector() {
        Coordinate position = new Coordinate(1, 1);
        Coordinate forward = new Coordinate(1, 2);
        Coordinate forwardRight = new Coordinate(2, 2);
        Coordinate right = new Coordinate(2, 1);
        Coordinate backwardRight = new Coordinate(2, 0);
        Coordinate backward = new Coordinate(1, 0);
        Coordinate backwardLeft = new Coordinate(0, 0);
        Coordinate left = new Coordinate(0, 1);
        Coordinate forwardLeft = new Coordinate(0, 2);

        assertEquals(Direction.FORWARD, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{forward}, position)).getDirection(), "Direction should be FORWARD");
        assertEquals(Direction.FORWARD_RIGHT, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{forwardRight}, position)).getDirection(), "Direction should be FORWARD_RIGHT");
        assertEquals(Direction.RIGHT, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{right}, position)).getDirection(), "Direction should be RIGHT");
        assertEquals(Direction.BACKWARD_RIGHT, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{backwardRight}, position)).getDirection(), "Direction should be BACKWARD_RIGHT");
        assertEquals(Direction.BACKWARD, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{backward}, position)).getDirection(), "Direction should be BACKWARD");
        assertEquals(Direction.BACKWARD_LEFT, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{backwardLeft}, position)).getDirection(), "Direction should be BACKWARD_LEFT");
        assertEquals(Direction.LEFT, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{left}, position)).getDirection(), "Direction should be LEFT");
        assertEquals(Direction.FORWARD_LEFT, ((RamMove) moveFactory.makeMove(Card.RAM, new Coordinate[]{forwardLeft}, position)).getDirection(), "Direction should be FORWARD_LEFT");
    }

    @Test
    @DisplayName("Invalid vector should throw exception")
    void testInvalidComputeVectorThrowsException() {
        Coordinate position = new Coordinate(0, 0);
        Coordinate invalidTarget = new Coordinate(5, 5);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            moveFactory.makeMove(Card.STEER, new Coordinate[]{invalidTarget}, position);
        }, "Invalid target should throw IllegalStateException");

        assertTrue(exception.getMessage().contains("Unexpected value"), "Exception message should indicate unexpected value");
    }

     */
}
