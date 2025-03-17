 package org.model;

import org.junit.jupiter.api.*;
import org.memento.IMemento;
import org.memento.MatchMemento;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.model.moves.RamMove;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MatchTest {

    Match match;

    @BeforeEach
    void setUp()
    {
        match = new Setup().withRockSpawner(new InactiveRockSpawner()).build().getMatch();
    }

    @AfterEach
    void tearDown()
    {
        this.match = null;
    }

    @Test
    @DisplayName("End turn increases numberTurns ")
    void end_Turn_Increases_NumberTurns()
    {
        match.endTurn();
        assertEquals(1,match.getNumberTurns());
    }

    @Test
    @DisplayName("End turn goes to next player")
    void end_Turn_Should_Go_To_Next_Player()
    {
        int player1 = match.getCurrentPlayer();
        match.endTurn();
        int player2 = match.getCurrentPlayer();
        assertNotEquals(player1, player2, "Players should have changed after ending turn");
        assertEquals(match.getActivePlayers().get(1), player2, "Player after ending turn should be second player in list.");
    }


    @Test
    @DisplayName("End last turn increases numberRounds")
    void end_Last_Turn_Increases_NumberRounds()
    {
        match.endTurn();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        assertEquals(2,match.getNumberRounds());
    }

    @Test
    @DisplayName("Transcription, when enabled, should not be empty after move")
    public void transcription_when_enabled_should_be_available_after_move()
    {
        match = new Setup().withTranscription().build().getMatch();
        match.executeMove(new ForwardMove(2));
        assertNotEquals("", match.getTranscript());
    }

    @Test
    @DisplayName("Loading a memento should return correct state")
    public void loading_memento_returns_correct_state()
    {
        MatchMemento matchMemento = (MatchMemento) match.stateInMemento();
        String json = matchMemento.getState();
        match.stateFromMemento(matchMemento);
        MatchMemento matchMemento2 = (MatchMemento) match.stateInMemento();
        String json2 = matchMemento2.getState();
        assertEquals(json, json2);
    }

    @Test
    public void winning_player_should_be_removed_from_active_players()
    {
        int activePLayer = match.getCurrentPlayer();
        match.executeMove(new ForwardMove(match.getBoard().maxProgress()));
        assertFalse(match.getActivePlayers().contains(activePLayer));
    }

    @Test
    public void when_all_players_but_one_become_winners_the_match_ends()
    {
        while(match.getActivePlayers().size()!=1)
            match.executeMove(new ForwardMove(match.getBoard().maxProgress()));
        assertFalse(match.isRunning());
    }


    @Test
    public void ramming_another_player_into_goal_lets_them_win()
    {
        int player = match.getCurrentPlayer();
        match.executeMove(new ForwardMove(match.getBoard().maxProgress()-1));
        Coordinate player1 = match.getCurrentPlayerPosition();
        match.endTurn();
        match.executeMove(new ForwardMove(match.getBoard().maxProgress()-2));
        match.executeMove(new RamMove(player1));
        assertFalse(match.getActivePlayers().contains(player));
    }




}
