package org.model;

import org.controller.MatchController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.util.T2;

import static org.junit.jupiter.api.Assertions.*;

class MatchControllerTest {
    /*
    private MatchController matchController;

    @BeforeEach
    void setUp() {
        matchController = new MatchController(new Setup().build());
    }

    @Test
    @DisplayName("Test initial state of MatchController")
    void testInitialState() {
        assertNull(matchController.getLockedCard(), "LockedCard should initially be null");
        assertNull(matchController.getTargets(), "Targets should initially be null");
        assertEquals(0, matchController.getTargetIndex(), "TargetIndex should initially be 0");
    }

    @Test
    @DisplayName("Choose a card and check required target count")
    void testChooseCard() {
        int targetCount = matchController.chooseCard(Card.LAY_MINES);
        assertEquals(2, targetCount, "LAY_MINES should require 2 target coordinates");
        assertEquals(Card.LAY_MINES, matchController.getLockedCard(), "LockedCard should be set to LAY_MINES");

        targetCount = matchController.chooseCard(Card.RAM);
        assertEquals(1, targetCount, "RAM should require 1 target coordinate");
        assertEquals(Card.RAM, matchController.getLockedCard(), "LockedCard should be set to RAM");

        targetCount = matchController.chooseCard(Card.FORWARD_ONE);
        assertEquals(0, targetCount, "FORWARD_ONE should require 0 target coordinates");
        assertNull(matchController.getLockedCard(), "LockedCard should be reset after executing move");
    }

    @Test
    @DisplayName("Set target coordinates and execute move")
    void testSetTarget() {
        matchController.chooseCard(Card.LAY_MINES);
        matchController.setTarget(new Coordinate(0, 0));
        matchController.setTarget(new Coordinate(1, 1));

        assertNull(matchController.getLockedCard(), "LockedCard should be null after move execution");
        assertNull(matchController.getTargets(), "Targets should be null after move execution");
        assertEquals(0, matchController.getTargetIndex(), "TargetIndex should be reset to 0 after move execution");
    }

    @Test
    @DisplayName("Remove a target coordinate")
    void testRemoveTarget() {
        matchController.chooseCard(Card.LAY_MINES);
        matchController.setTarget(new Coordinate(0, 0));
        matchController.setTarget(new Coordinate(1, 1));

        // Remove the first target
        matchController.setTarget(new Coordinate(0, 0));

        assertEquals(1, matchController.getTargets().length, "Only one target should remain");
        assertEquals(new Coordinate(1, 1), matchController.getTargets()[0], "Remaining target should be (1,1)");
    }

    @Test
    @DisplayName("Execute move with correct parameters")
    void testExecuteMove() {
        matchController.chooseCard(Card.RAM);
        matchController.setTarget(new Coordinate(2, 2));
        T2<Board, Boolean> result = matchController.executeMove();

        assertNotNull(result, "Result of executeMove should not be null");
        assertNotNull(result.e1(), "Board should not be null");
    }*/
}
