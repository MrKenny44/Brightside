package org.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.model.cards.*;
import org.model.moves.ForwardMove;
import org.model.moves.Move;

import java.util.ArrayList;

public class MatchTest {

    Match match;

    //TODO: endturn tests
    //TODO: endround tests

    @BeforeEach
    void setUp() {
        match = new Setup().build().getMatch();
    }

    /*
    @Test
    @DisplayName("Execute Move changes board")
    void test_If_ExecuteMove_Changes_Board() {
        Move move = new ForwardMove(1);
        match.executeMove(move);
        Coordinate afterMove = match.getBoard().findShip(match.getCurrentPlayer().getPlayerID());
        assertEquals(2, afterMove.progress());
    }
    */

    @Test
    @DisplayName("End turn increases numberTurns ")
    void end_Turn_Increases_NumberTurns() {
        match.endTurn();
        assertEquals(1,match.getNumberTurns());
    }

    @Test
    @DisplayName("End turn goes to next player")
    void end_Turn_Should_Go_To_Next_Player() {
        Player player1 = match.getCurrentPlayer();
        match.endTurn();
        Player player2 = match.getCurrentPlayer();
        assertNotEquals(player1, player2, "Players should have changed after ending turn");
        assertEquals(match.getPlayers().get(1), player2, "Player after ending turn should be second player in list.");
    }


    @Test
    @DisplayName("End last turn increases numberRounds")
    void end_Last_Turn_Increases_NumberRounds() {
        match.endTurn();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        assertEquals(2,match.getNumberRounds());
    }

}
