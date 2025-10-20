package org.model.match;

import org.junit.jupiter.api.*;
import org.memento.MatchMemento;
import org.model.board.GameBoard;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.ForwardOne;
import org.model.cards.Ram;
import org.model.entities.Ship;
import org.model.moves.CheatSkipToFinishLine;
import org.model.moves.ForwardMove;
import org.model.moves.RamMove;
import org.model.player.HumanPlayer;
import org.model.player.Player;
import org.model.cards.ForwardTwo;
import org.online.MatchProxy;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchTest
{
	MatchProxy matchProxy;


	@BeforeEach
	void setUp()
	{
		matchProxy = new Setup().withRockSpawner(new InactiveRockSpawner()).build();
	}

	@Test
	void when_a_player_successfully_plays_a_card_they_no_longer_have_it_in_their_hand()
	{
		var idOfPlayer = 0;
		var board = new GameBoard(5, 5)
			.placeEntity(new Coordinate(2,2), new Ship(idOfPlayer));

		var fwdInHand = new ForwardOne();
		var testLoadout = Loadout.withTestHand(fwdInHand);

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(fwdInHand, noTargetsNeeded);

		assertEquals(0, testedMatch.currentPlayerHandSize());
	}

	@Test
	void when_a_player_tries_playing_a_card_they_do_not_hold_then_the_card_stays_on_their_hand()
	{
		var idOfPlayer = 0;
		var board = new GameBoard(5, 5)
			.placeEntity(new Coordinate(2,2), new Ship(idOfPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(new ForwardTwo(), noTargetsNeeded);

		assertEquals(1, testedMatch.currentPlayerHandSize());
	}

	@Test
	void when_a_player_tries_playing_a_card_they_do_not_hold_then_the_move_is_not_made()
	{
		var idOfPlayer = 0;
		var originalShipPosition = new Coordinate(2,2);
		var targetShipPosition = new Coordinate(2,3);
		var board = new GameBoard(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer));

		var testLoadout = Loadout.withTestHand(new ForwardOne());

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(new ForwardTwo(), noTargetsNeeded);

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
		var board = new GameBoard(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer));

		var fwdInHand = new ForwardOne();
		var testLoadout = Loadout.withTestHand(fwdInHand);

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(fwdInHand, noTargetsNeeded);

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

		var board = new GameBoard(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer))
			.placeEntity(targetShipPosition, new Ship(idOfOtherPlayer));

		var fwdInHand = new ForwardOne();
		var testLoadout = Loadout.withTestHand(fwdInHand);

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(fwdInHand, noTargetsNeeded);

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
	void the_current_player_has_won_if_they_reached_the_finish_line()
	{
		var idOfPlayer = 0;
		var originalShipPosition = new Coordinate(2, 4);
		var board = new GameBoard(5, 5)
			.placeEntity(originalShipPosition, new Ship(idOfPlayer));

		var fwdInHand = new ForwardOne();
		var testLoadout = Loadout.withTestHand(fwdInHand);

		var player = new HumanPlayer(idOfPlayer, testLoadout);
		var players = new ArrayList<Player>(List.of(player));

		var testedMatch = new Match(new ArrayList<>(), players, board, player);
		var noTargetsNeeded = new Coordinate[]{};

		testedMatch.currentPlayerPlayCard(fwdInHand, noTargetsNeeded);

		assertTrue(testedMatch.currentPlayerHasWon());
	}

	@Test
	void ending_a_turn_counts_toward_the_number_of_recorded_turns()
	{
		int correct = (matchProxy.numberTurns() + 1) % matchProxy.activePlayers().size();
		matchProxy.endTurn();
		int numberAfter = matchProxy.numberTurns();
		assertEquals(correct, numberAfter);
	}

	@Test
	void ending_a_turn_results_in_the_next_player_having_the_turn()
	{
		int player1 = matchProxy.currentTurn();
		matchProxy.endTurn();
		int player2 = matchProxy.currentTurn();
		assertNotEquals(player1, player2);
	}

	@Test
	void ending_all_turns_in_a_round_results_in_the_first_player_having_the_turn_again()
	{
		var testedMatch = new Setup().withHumanPlayers(2).build();

		assertEquals(1, testedMatch.currentTurn());
		assertEquals(1, testedMatch.numberRounds());

		testedMatch.endTurn();
		testedMatch.endTurn();

		assertEquals(1, testedMatch.currentTurn());
		assertEquals(2, testedMatch.numberRounds());
	}

	@Test
	void when_a_player_wins_then_the_next_player_has_the_turn()
	{

		var testedMatch = new Setup()
			.withHumanPlayers(3)
			.withRockSpawner(new InactiveRockSpawner())
			.build();

		int currentPlayerBefore = testedMatch.currentTurn();
		var move = new CheatSkipToFinishLine();
		testedMatch.match().executeCheatMove(new ForwardOne(), move);
		int currentPlayerAfter = testedMatch.currentTurn();
		assertNotEquals(currentPlayerBefore, currentPlayerAfter);
	}

	@Test
	void transcription_when_enabled_is_available_after_move()
	{
		matchProxy = new Setup().build();
		matchProxy.match().executeCheatMove(new ForwardTwo(), new ForwardMove(2));
		assertNotEquals("", matchProxy.transcribe());
	}

	@Test
	void loading_memento_should_return_correct_state()
	{
		MatchMemento matchMemento = (MatchMemento) matchProxy.match().stateInMemento();
		String json = matchMemento.getState();
		matchProxy.match().stateFromMemento(matchMemento);
		MatchMemento matchMemento2 = (MatchMemento) matchProxy.match().stateInMemento();
		String json2 = matchMemento2.getState();
		assertEquals(json, json2);
	}

	@Test
	void a_winning_player_is_no_longer_an_active_player()
	{
		int activePLayer = matchProxy.currentTurn();
		matchProxy.match().executeCheatMove(new ForwardOne(), new ForwardMove(matchProxy.board().maxProgress()));
		assertFalse(matchProxy.activePlayers().contains(activePLayer));
	}

	@Test
	void when_all_players_but_one_become_winners_the_match_ends()
	{
		var testedMatch
			= new Setup()
			.withStartingCards(List.of(new ForwardOne(), new ForwardOne()))
			.withHumanPlayers(3)
			.withRockSpawner(new InactiveRockSpawner())
			.build();

		testedMatch.match().executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
		testedMatch.match().executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
		assertTrue(testedMatch.isOver());
	}


	@Test
	void ramming_another_player_into_goal_should_let_them_win()
	{
		int player = matchProxy.currentTurn();
		matchProxy.match().executeCheatMove(new ForwardOne(), new ForwardMove(
			matchProxy.board().maxProgress()-1));
		Coordinate player1 = matchProxy.currentPlayerPosition();
		matchProxy.endTurn();
		matchProxy.match().executeCheatMove(new ForwardOne(), new ForwardMove(
			matchProxy.board().maxProgress()-2));
		matchProxy.match().executeCheatMove(new Ram(), new RamMove(player1));
		assertFalse(matchProxy.activePlayers().contains(player));
	}

	@Test
	void an_active_player_can_be_found_by_their_id()
	{
		Player actualPlayer = matchProxy.activePlayerByID(matchProxy.currentTurn());
		assertEquals(matchProxy.currentTurn(), actualPlayer.getPlayerID());
	}

	@Test
	void if_player_id_is_not_present_find_player_in_actives_returns_null()
	{
		int notAPlayer = 452342342;
		Player actualPlayer = matchProxy.activePlayerByID(notAPlayer);
		assertNull(actualPlayer);
	}

	@Test
	void if_player_id_is_present_find_player_by_id_finds_player()
	{
		Player actualPlayer = matchProxy.activePlayerByID(matchProxy.currentTurn());
		Player player = matchProxy.activePlayerByID(actualPlayer.getPlayerID());
		assertEquals(actualPlayer, player);
	}

	@Test
	void if_player_id_is_not_present_find_player_by_id_returns_null()
	{
		int notAPlayer = 452342342;
		Player player = matchProxy.activePlayerByID(notAPlayer);
		assertNull(player);
	}
}
