package org.model.match;

import org.junit.jupiter.api.*;
import org.memento.MatchMemento;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.ForwardOne;
import org.model.entities.Ship;
import org.model.moves.ForwardMove;
import org.model.moves.RamMove;
import org.model.player.HumanPlayer;
import org.model.player.Player;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchTest
{
	Match match;

	@BeforeEach
	void setUp()
	{
		match = new Setup().withRockSpawner(new InactiveRockSpawner()).build();
	}

	/*
	This commented-out test documents what the Match class is actually supposed to do:
	Drive the interaction between players, their cards, and the board.
	It does not currently do any of this, this test fails.
	Right now, the functionality that belongs here is only served
	(unsuccessfully) by MatchController, which is to say: the user interface.
	This test passing marks the milestone of solving that mistake.
	*/
	@Test
	void when_a_player_successfully_plays_a_card_they_no_longer_have_it_in_their_hand()
	{
		var idOfPlayer = 0;
		var board = new Board(5, 5)
			.placeEntity(new Coordinate(2,2), new Ship(idOfPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(0, noTargetsNeeded);

		assertEquals(0, testedMatch.currentPlayerHand().size());
	}

	@Test
	void when_a_player_tries_playing_a_card_they_do_not_hold_then_the_card_stays_on_their_hand()
	{
		var idOfPlayer = 0;
		var board = new Board(5, 5)
			.placeEntity(new Coordinate(2,2), new Ship(idOfPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(1, noTargetsNeeded);

		assertEquals(1, testedMatch.currentPlayerHand().size());
	}

	@Test
	void when_a_player_tries_playing_a_card_they_do_not_hold_then_the_move_is_not_made()
	{
		var idOfPlayer = 0;
		var originalShipPosition = new Coordinate(2,2);
		var targetShipPosition = new Coordinate(2,3);
		var board = new Board(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(1, noTargetsNeeded);

		assertTrue(
			testedMatch
				.shipAtCoordinate(originalShipPosition)
				.filter(ship -> ship.isShip(idOfPlayer))
				.isPresent());
		assertTrue(
			testedMatch
				.shipAtCoordinate(targetShipPosition)
				.isEmpty());
	}

	@Test
	void when_a_player_plays_a_card_they_hold_in_a_valid_move_then_that_move_is_made()
	{
		var idOfPlayer = 0;
		var originalShipPosition = new Coordinate(2,2);
		var targetShipPosition = new Coordinate(2,3);
		var board = new Board(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(0, noTargetsNeeded);

		assertTrue(
			testedMatch
				.shipAtCoordinate(originalShipPosition)
				.isEmpty());
		assertTrue(
			testedMatch
				.shipAtCoordinate(targetShipPosition)
				.filter(ship -> ship.isShip(idOfPlayer))
				.isPresent());
	}

	@Test
	void when_a_player_plays_a_card_they_hold_but_the_move_is_invalid_then_that_move_is_not_made_and_the_card_stays_in_their_hand()
	{
		var idOfPlayer = 0;
		var idOfOtherPlayer = 1;
		var originalShipPosition = new Coordinate(2,2);
		var targetShipPosition = new Coordinate(2,3);

		var board = new Board(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer))
			.placeEntity(targetShipPosition, new Ship(idOfOtherPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(0, noTargetsNeeded);

		assertTrue(
			testedMatch
				.shipAtCoordinate(originalShipPosition)
				.filter(ship -> ship.isShip(idOfPlayer))
				.isPresent());

		assertTrue(
			testedMatch
				.shipAtCoordinate(targetShipPosition)
				.filter(ship -> ship.isShip(idOfOtherPlayer))
				.isPresent());

		assertEquals(1, player.hand().size());
	}

	@Test
	void ending_a_turn_counts_toward_the_number_of_recorded_turns()
	{
		int correct = (match.numberTurns() + 1) % match.activePlayers().size();
		match.endTurn();
		int numberAfter = match.numberTurns();
		assertEquals(correct, numberAfter);
	}

	@Test
	void ending_a_turn_results_in_the_next_player_having_the_turn()
	{
		int player1 = match.currentTurn();
		match.endTurn();
		int player2 = match.currentTurn();
		assertNotEquals(player1, player2);
	}


	@Test
	void ending_the_last_turn_in_a_round_counts_toward_the_recorded_number_of_rounds()
	{
		for(int i = 0; i < match.activePlayers().size(); i++)
		{
			match.endTurn();
		}
		assertEquals(2,match.numberRounds());
	}

	@Test
	void transcription_when_enabled_is_available_after_move()
	{
		match = new Setup().build();
		match.executeMove(new ForwardMove(2));
		assertNotEquals("", match.getTranscript());
	}

	@Test
	void loading_memento_should_return_correct_state()
	{
		MatchMemento matchMemento = (MatchMemento) match.stateInMemento();
		String json = matchMemento.getState();
		match.stateFromMemento(matchMemento);
		MatchMemento matchMemento2 = (MatchMemento) match.stateInMemento();
		String json2 = matchMemento2.getState();
		assertEquals(json, json2);
	}

	@Test
	void a_winning_player_is_no_longer_an_active_player()
	{
		int activePLayer = match.currentTurn();
		match.executeMove(new ForwardMove(match.board().maxProgress()));
		assertFalse(match.activePlayers().contains(activePLayer));
	}

	@Test
	void when_all_players_but_one_become_winners_the_match_ends()
	{
		while(match.activePlayers().size()!=1)
		{
			match.executeMove(new ForwardMove(match.board().maxProgress()));
		}
		assertFalse(match.isRunning());
	}


	@Test
	void ramming_another_player_into_goal_should_let_them_win()
	{
		int player = match.currentTurn();
		match.executeMove(new ForwardMove(match.board().maxProgress()-1));
		Coordinate player1 = match.currentPlayerPosition();
		match.endTurn();
		match.executeMove(new ForwardMove(match.board().maxProgress()-2));
		match.executeMove(new RamMove(player1));
		assertFalse(match.activePlayers().contains(player));
	}

	@Test
	void an_active_player_can_be_found_by_their_id()
	{
		Player actualPlayer = match.findPlayerInActives(match.currentTurn());
		assertEquals(match.currentTurn(), actualPlayer.getPlayerID());
	}

	@Test
	void if_player_id_is_not_present_find_player_in_actives_returns_null()
	{
		int notAPlayer = 452342342;
		Player actualPlayer = match.findPlayerInActives(notAPlayer);
		assertNull(actualPlayer);
	}

	@Test
	void if_player_id_is_present_find_player_by_id_finds_player()
	{
		Player actualPlayer = match.findPlayerInActives(match.currentTurn());
		Player player = match.findPlayerByID(actualPlayer.getPlayerID());
		assertEquals(actualPlayer, player);
	}

	@Test
	void if_player_id_is_not_present_find_player_by_id_returns_null()
	{
		int notAPlayer = 452342342;
		Player player = match.findPlayerByID(notAPlayer);
		assertNull(player);
	}
}
