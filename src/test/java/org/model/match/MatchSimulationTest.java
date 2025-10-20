package org.model.match;

import org.model.moves.IncompleteMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.player.Player;
import org.model.moves.ForwardMove;
import org.online.MatchProxy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchSimulationTest
{

    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp()
    {
        matchSimulation = new MatchSimulation();
    }

    @Test
    void if_match_is_simulated_simulation_is_not_a_reference_of_match()
    {
        MatchProxy matchProxy = createMatch();
        matchSimulation.createSimulation(matchProxy.match());
        Match simulation = matchSimulation.getSimulation();
        assertNotEquals(matchProxy.match(), simulation);
    }

    @Test
    void when_calculating_all_possible_moves_having_fwd1_fwd2_steer_createMoveList_returns_four_moves()
    {
        MatchProxy matchProxy = createMatch(new ForwardOne(), new Steer(), new ForwardTwo());
        matchSimulation.createSimulation(matchProxy.match());
        List<IncompleteMove> moves = matchSimulation.createBotMoveComponentsList();
        assertEquals(4, moves.size());
    }

    @Test
    void when_calculating_all_possible_moves_having_ram_maneuver_broadsideLeft_createMoveList_returns_three_moves()
    {
        MatchProxy matchProxy = createMatch(new Ram(), new Maneuver(), new BroadsideLeft());
        matchSimulation.createSimulation(matchProxy.match());
        List<IncompleteMove> moves = matchSimulation.createBotMoveComponentsList();
        assertEquals(3, moves.size());
    }

    @Test
    void when_calculating_all_possible_moves_having_boardSideRight_and_valid_hook_createMoveList_returns_two_moves()
    {
        MatchProxy matchProxy = createMatch(new BroadsideRight(), new Hook());
        matchProxy.match().executeCheatMove(new ForwardTwo(), new ForwardMove(2));
        matchProxy.endTurn();

        matchSimulation.createSimulation(matchProxy.match());
        List<IncompleteMove> moves = matchSimulation.createBotMoveComponentsList();
        assertEquals(2, moves.size());
    }

    @Test
    void when_calculating_all_possible_moves_having_lay_mines_createMoveList_returns_all_possible_moves()
    {
        MatchProxy matchProxy = createMatch(new LayMines());
        matchSimulation.createSimulation(matchProxy.match());
        List<IncompleteMove> moves = matchSimulation.createBotMoveComponentsList();
        assertEquals(10, moves.size());
    }

    @Test
    void if_no_move_is_possible_createMoveList_returns_empty_list()
    {
        MatchProxy matchProxy = createMatch(new Hook(), new Hook());
        matchSimulation.createSimulation(matchProxy.match());
        List<IncompleteMove> moves = matchSimulation.createBotMoveComponentsList();
        assertTrue(moves.isEmpty());
    }

    @Test
    void when_playing_a_card_matchSimulation_finds_equivalent_and_removes_card_from_player_hand()
    {
        MatchProxy matchProxy = createMatch(new ForwardOne());
        matchSimulation.createSimulation(matchProxy.match());
        ForwardMove forwardMove = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), forwardMove);

        Match sim = matchSimulation.getSimulation();
        Player currentPlayer = sim.activePlayerByID(matchSimulation.getSimulation().currentTurn());
        List<Card> hand = currentPlayer.loadout().hand();
        assertTrue(hand.isEmpty());
    }

    @Test
    void if_played_card_is_not_in_hand_of_player_matchSimulation_does_not_execute_move_and_no_card_is_removed()
    {
        MatchProxy matchProxy = createMatch(new ForwardOne());
        matchSimulation.createSimulation(matchProxy.match());
        ForwardMove forwardMove = new ForwardMove(2);
        matchSimulation.executeMove(new ForwardTwo(), forwardMove);

        Match sim = matchSimulation.getSimulation();
        Player currentPlayer = sim.activePlayerByID(matchSimulation.getSimulation().currentTurn());
        List<Card> hand = currentPlayer.loadout().hand();
        assertFalse(hand.isEmpty());
    }

    private MatchProxy createMatch(Card... cards)
    {
        return new Setup()
                .withHumanPlayers(2)
                .withStartingCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build();
    }

}
