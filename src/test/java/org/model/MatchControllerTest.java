package org.model;

import org.controller.MatchController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.cards.LayMines;
import org.model.cards.Ram;
import org.util.T2;

import static org.junit.jupiter.api.Assertions.*;

class MatchControllerTest {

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
        int targetCount = matchController.chooseCard(new LayMines());
        assertEquals(2, targetCount, "LAY_MINES should require 2 target coordinates");
        assertEquals(new LayMines(), matchController.getLockedCard(), "LockedCard should be set to LAY_MINES");

        targetCount = matchController.chooseCard(new Ram());
        assertEquals(1, targetCount, "RAM should require 1 target coordinate");
        assertEquals(new Ram(), matchController.getLockedCard(), "LockedCard should be set to RAM");

        targetCount = matchController.chooseCard(new ForwardOne());
        assertEquals(0, targetCount, "FORWARD_ONE should require 0 target coordinates");
        assertNull(matchController.getLockedCard(), "LockedCard should be reset after executing move");
    }

    @Test
    @DisplayName("Set target coordinates and execute move")
    void testSetTarget() {
        matchController.chooseCard(new LayMines());
        matchController.setTarget(new Coordinate(0, 0));
        matchController.setTarget(new Coordinate(1, 1));

        assertNull(matchController.getLockedCard(), "LockedCard should be null after move execution");
        assertNull(matchController.getTargets(), "Targets should be null after move execution");
        assertEquals(0, matchController.getTargetIndex(), "TargetIndex should be reset to 0 after move execution");
    }

    @Test
    @DisplayName("Remove a target coordinate")
    void testRemoveTarget() {
        matchController.chooseCard(new LayMines());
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
        matchController.chooseCard(new Ram());
        matchController.setTarget(new Coordinate(2, 2));
        Board result = matchController.executeMove();

        assertNotNull(result, "Board should not be null");
    }
}
