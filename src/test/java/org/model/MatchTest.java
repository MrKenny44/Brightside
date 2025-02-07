 package org.model;

import org.junit.jupiter.api.*;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.entities.Ship;
import org.model.moves.ForwardMove;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MatchTest {

    Match match;

    @BeforeEach
    void setUp() {
        match = new Setup().withDevSave().build().getMatch();
    }

    @AfterEach
    void tearDown()
    {
        this.match = null;
    }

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
        assertEquals(match.findPlayerInActives(match.getActivePlayers().get(1)), player2, "Player after ending turn should be second player in list.");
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
