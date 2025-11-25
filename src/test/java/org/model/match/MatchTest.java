package org.model.match;

import org.junit.jupiter.api.*;
import org.memento.MatchMemento;
import org.model.board.Direction;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchTest
{
	Match match;


	@BeforeEach
	void setUp()
	{
		match = new Setup()
			.withRockSpawner(new InactiveRockSpawner())
			.withTurnOrderKeptTopToBottom(true)
			.withTurnOrderMixed(false)
			.build();
	}

	@Test
	void when_a_player_successfully_plays_a_card_they_no_longer_have_it_in_their_hand()
	{
		var testedMatch = new Setup()
			.withHumanPlayers(3)
			.withStartingCards(List.of(new ForwardOne()))
			.withRockSpawner(new InactiveRockSpawner())
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.build();

		testedMatch.currentPlayerPlayCard(new ForwardOne(), null);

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
		var testedMatch = new Setup()
			.withHumanPlayers(3)
			.withStartingCards(List.of(new ForwardOne()))
			.withRockSpawner(new InactiveRockSpawner())
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.build();

		var previousPosition = testedMatch.currentPlayerPosition();
		var targetPosition = previousPosition.plus(Direction.FORWARD);

		testedMatch.currentPlayerPlayCard(new ForwardOne(), null);

		assertEquals(targetPosition, testedMatch.currentPlayerPosition());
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
		var testedMatch = new Setup()
			.withHumanPlayers(3)
			.withStartingCards(List.of(new ForwardOne()))
			.withRockSpawner(new InactiveRockSpawner())
			.withTurnOrderKeptTopToBottom(true)
			.withTurnOrderMixed(false)
			.build();

		testedMatch.executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());

		assertTrue(testedMatch.winners().stream().anyMatch(p -> p.getPlayerID() == 1));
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
	void when_a_player_wins_then_the_turn_does_not_automatically_switch_over_to_the_next_player()
	{

		var testedMatch = new Setup()
			.withHumanPlayers(3)
			.withRockSpawner(new InactiveRockSpawner())
			.build();

		int currentPlayerBefore = testedMatch.currentTurn();
		var move = new CheatSkipToFinishLine();
		testedMatch.executeCheatMove(new ForwardOne(), move);
		int currentPlayerAfter = testedMatch.currentTurn();
		assertEquals(currentPlayerBefore, currentPlayerAfter);
	}

	@Test
	void transcription_when_enabled_is_available_after_move()
	{
		match = new Setup().build();
		match.executeCheatMove(new ForwardTwo(), new ForwardMove(2));
		assertNotEquals("", match.transcribe());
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
		match.executeCheatMove(new ForwardOne(), new ForwardMove(match.board().maxProgress()));
		assertFalse(match.activePlayerIDs().contains(activePLayer));
	}

	@Test void
	winning_players_are_ranked_by_the_order_in_which_they_reach_the_highest_possible_progress()
	{
		var testedMatch
			= new Setup()
			.withStartingCards(List.of(new ForwardOne(), new ForwardOne()))
			.withHumanPlayers(3)
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.withRockSpawner(new InactiveRockSpawner())
			.build();

		testedMatch.executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
		testedMatch.endTurn();
		testedMatch.executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
		assertTrue(testedMatch.isOver());

		var expectedWinners = Arrays.asList(1,2);
		assertEquals(expectedWinners, testedMatch.winners().stream().map(Player::getPlayerID).toList());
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

		testedMatch.executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
		testedMatch.endTurn();
		testedMatch.executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
		assertTrue(testedMatch.isOver());
	}


	@Test
	void ramming_another_player_into_goal_should_let_them_win()
	{
		var player = match.currentPlayer();
		match.executeCheatMove(new ForwardOne(), new ForwardMove(
			match.maxProgress()-2)); // One before finish line
		Coordinate player1position = match.currentPlayerPosition();
		match.endTurn();
		match.executeCheatMove(new ForwardOne(), new ForwardMove(
			match.maxProgress()-3)); // Two before finish line
		match.executeCheatMove(new Ram(), new RamMove(player1position));
		assertFalse(match.winners().contains(player));
	}

	@Test
	void an_active_player_can_be_found_by_their_id()
	{
		Player actualPlayer = match.currentPlayer();
		assertEquals(match.currentTurn(), actualPlayer.getPlayerID());
	}

	@Test
	void if_a_player_forfeits_they_are_removed_from_board()
	{
		Match testMatch = new Setup().withRockSpawner(new InactiveRockSpawner())
				.withTurnOrderMixed(false)
				.withTurnOrderKeptTopToBottom(true)
				.withHumanPlayers(3)
				.build();

		testMatch.forfeit();
		testMatch.endTurn();
		assertThrows(RuntimeException.class, () ->
		{
			testMatch.coordinateOfPlayer(1);
		});
	}

	@Test
	void if_a_player_forfeits_they_are_no_longer_active_or_winners()
	{
		Match testMatch = new Setup().withRockSpawner(new InactiveRockSpawner())
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.withHumanPlayers(3)
			.build();

		testMatch.forfeit();
		testMatch.endTurn();

		assertFalse(testMatch.activePlayerIDs().contains(1));
		assertTrue(testMatch.winners()
			.stream()
			.map(Player::getPlayerID)
			.noneMatch(id -> id == 1));
	}

	@Test
	void a_player_cant_forfeit_when_the_game_is_over()
	{
		Match testMatch = new Setup().withRockSpawner(new InactiveRockSpawner())
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.withHumanPlayers(3)
			.build();

		testMatch.forfeit();
		testMatch.endTurn();

		testMatch.forfeit();
		testMatch.endTurn();

		testMatch.forfeit();
		testMatch.endTurn();

		assertTrue(testMatch.activePlayerIDs().contains(3));
	}

	/*

	@Test
	void if_a_player_forfeits_they_are_behind_the_last_player_who_finished()
	{
		fail();
	}
	 */
}
