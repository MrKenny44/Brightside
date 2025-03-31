package org.model.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Player;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.player.strategy.MatchSimulation;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MatchSimulationTest {

    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp() {
        matchSimulation = new MatchSimulation();
    }

    @Test
    void if_match_is_simulated_simulation_is_not_a_reference_of_match()
    {
        Match match = new Setup().build().getMatch();
        matchSimulation.createSimulation(match);
        Match simulation = matchSimulation.getSimulation();
        assertNotEquals(match, simulation);
    }

    @Test
    void when_calculating_all_possible_moves_having_fwd1_fwd2_steer_createMoveList_returns_four_moves()
    {
        Match match = new Setup()
                .withBoard(7,20)
                .withCards(List.of(new ForwardOne(), new Steer(), new ForwardTwo()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        matchSimulation.createSimulation(match);
        List<Move> moves = matchSimulation.extractMovesFromMap(matchSimulation.createMoveMap());
        assertEquals(4, moves.size());
    }

    @Test
    void when_calculating_all_possible_moves_having_ram_maneuver_broadsideLeft_createMoveList_returns_four_moves()
    {
        Match match = new Setup()
                .withBoard(7,20)
                .withPlayers(2)
                .withCards(List.of(new Ram(), new Maneuver(), new BroadsideLeft()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        matchSimulation.createSimulation(match);
        List<Move> moves = matchSimulation.extractMovesFromMap(matchSimulation.createMoveMap());
        assertEquals(3, moves.size());
    }

    @Test
    void when_calculating_all_possible_moves_having_boardsideRight_and_valid_hook_createMoveList_returns_two_moves()
    {
        Match match = new Setup()
                .withBoard(7,20)
                .withPlayers(2)
                .withCards(List.of(new BroadsideRight(), new Hook()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        match.executeMove(new ForwardMove(2));
        match.endTurn();

        matchSimulation.createSimulation(match);
        List<Move> moves = matchSimulation.extractMovesFromMap(matchSimulation.createMoveMap());
        assertEquals(2, moves.size());
    }

    @Test
    void when_calculating_all_possible_moves_having_lay_mines_createMoveList_returns_all_possible_moves()
    {
        Match match = new Setup()
                .withBoard(5,10)
                .withPlayers(1)
                .withCards(List.of(new LayMines()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        matchSimulation.createSimulation(match);
        List<Move> moves = matchSimulation.extractMovesFromMap(matchSimulation.createMoveMap());
        assertEquals(10, moves.size());
    }

    @Test
    void if_no_move_is_possible_createMoveList_returns_empty_list()
    {
        Match match = new Setup()
                .withBoard(7,20)
                .withPlayers(1)
                .withCards(List.of(new Ram(), new Maneuver(), new Hook()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        matchSimulation.createSimulation(match);
        List<Move> moves = matchSimulation.extractMovesFromMap(matchSimulation.createMoveMap());
        assertTrue(moves.isEmpty());
    }

    @Test
    void when_playing_a_card_matchSimulation_finds_equivalent_and_removes_card_from_player_hand()
    {
        Match match = new Setup()
                .withBoard(7,20)
                .withPlayers(1)
                .withCards(List.of(new ForwardOne()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        matchSimulation.createSimulation(match);
        ForwardMove forwardMove = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), forwardMove);

        Match sim = matchSimulation.getSimulation();
        Player currentPlayer = sim.findPlayerInActives(matchSimulation.getSimulation().getCurrentPlayer());
        List<Card> hand = currentPlayer.getLoadout().getHand();
        assertTrue(hand.isEmpty());
    }

    @Test
    void if_played_card_is_not_in_hand_of_player_matchSimulation_does_not_execute_move_and_no_card_is_removed()
    {
        Match match = new Setup()
                .withBoard(7,20)
                .withPlayers(1)
                .withCards(List.of(new ForwardOne()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();

        matchSimulation.createSimulation(match);
        ForwardMove forwardMove = new ForwardMove(2);
        matchSimulation.executeMove(new ForwardTwo(), forwardMove);

        Match sim = matchSimulation.getSimulation();
        Player currentPlayer = sim.findPlayerInActives(matchSimulation.getSimulation().getCurrentPlayer());
        List<Card> hand = currentPlayer.getLoadout().getHand();
        assertFalse(hand.isEmpty());
    }

}
