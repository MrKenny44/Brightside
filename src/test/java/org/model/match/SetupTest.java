package org.model.match;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.model.cards.*;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.HumanPlayer;
import org.model.player.Player;
import org.model.player.strategy.MaximizeGain;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SetupTest
{

	Setup setup;
	List<Card> cards;

	@BeforeEach
	void setUp()
	{
		setup = new Setup();
		cards = new ArrayList<>();
		cards.add(new BroadsideLeft());
		cards.add(new Ram());
		cards.add(new ForwardOne());
		cards.add(new Maneuver());
		cards.add(new Hook());
	}


	@Test
	void withBoard_should_return_correct_board_size()
	{
		setup.withBoard(Setup.MINIMUM_BOARD_LANE,Setup.MINIMUM_BOARD_PROGRESS);
		assertEquals(Setup.MINIMUM_BOARD_PROGRESS, setup.board.maxProgress());
		assertEquals(Setup.MINIMUM_BOARD_LANE, setup.board.maxLane());
	}

	@Test
	void withCurrentPlayer_should_return_correct_player()
	{
		setup.withHumanPlayers(2).withStartingPlayer(setup.players.get(1));
		assertEquals(setup.currentPlayer, setup.players.get(1));
	}

	@Test
	void withHumanPlayers_should_return_correct_player_amount()
	{
		setup.withHumanPlayers(3).build();
		assertEquals(3, setup.players.size());
	}

	@Test
	void withStartingCards_should_return_correct_card_set()
	{
		setup.withHumanPlayers(2).withStartingCards(cards).build();
		assertEquals(5, setup.players.getFirst().loadout().getDiscardPile().size()
				+ setup.players.getFirst().loadout().hand().size()
				+ setup.players.getFirst().loadout().getDrawPile().size());
	}

	@Test
	void given_negative_player_count_should_create_default_player_list()
	{
		setup.withHumanPlayers(-1).build();
		assertEquals(setup.board.maxLane(), setup.players.size());
	}

	@Test
	void not_explicitly_calling_loadout_build()
	{
		setup.build();
		int loadoutSize = setup.currentPlayer.loadout().getDiscardPile().size()
				+ setup.currentPlayer.loadout().getDrawPile().size()
				+ setup.currentPlayer.loadout().getDiscardPile().size()
				+ setup.currentPlayer.loadout().hand().size();
		assertEquals(12, loadoutSize);
	}

	@Test
	void building_with_transcription_should_initialize_transcription()
	{
		Match match = setup.build();
		assertNotNull(match.transcribe());
	}

	@Test
	void board_with_maxLane_smaller_than_minimum_should_set_minimum()
	{
		int maxLane = 1;
		int maxProgress = 20;
		Match match = setup.withBoard(maxLane,maxProgress).build();
		assertEquals(Setup.MINIMUM_BOARD_LANE, match.board().maxLane());
		assertEquals(maxProgress, match.board().maxProgress());
	}

	@Test
	void board_with_maxProgress_smaller_than_minimum_should_set_minimum()
	{
		int maxLane = 10;
		int maxProgress = 1;
		Match match = setup.withBoard(maxLane,maxProgress).build();
		assertEquals(maxLane, match.board().maxLane());
		assertEquals(Setup.MINIMUM_BOARD_PROGRESS, match.board().maxProgress());
	}

	@Test
	void multiple_calls_of_with_players_should_increase_players_list()
	{
		Match match = setup.withHumanPlayers(3).withHumanPlayers(4).build();
		assertEquals(7, match.startingPlayerOrder().size());
	}

	@Test
	void multiple_calls_of_with_cards_should_set_last_call()
	{
		List<Card> cards1= List.of(new BroadsideLeft(), new Ram(), new ForwardOne(), new Maneuver(), new Hook());
		List<Card> cards2= List.of(new Steer(), new ForwardOne());
		Match match = setup.withStartingCards(cards1).withStartingCards(cards2).build();
		assertEquals(cards2, match.startingLoadout());
	}

	@Test
	void multiple_calls_of_with_starting_player_should_set_last_call()
	{
		List<HumanPlayer> players = new ArrayList<>();
		HumanPlayer p = new HumanPlayer(42, new Loadout(List.of()));
		players.add(p);
		players.add(new HumanPlayer(43, new Loadout(List.of())));
		players.add(new HumanPlayer(44, new Loadout(List.of())));

		Match match = setup
				.withHumanPlayers(players)
				.withStartingPlayer(setup.players.get(1))
				.withStartingPlayer(p).build();

		assertEquals(p.getPlayerID(), match.currentTurnID());
	}

	@Test
	void multiple_calls_of_with_board_should_set_last_call()
	{
		Match match = setup.withBoard(7,20)
                .withBoard(Setup.MINIMUM_BOARD_LANE,Setup.MINIMUM_BOARD_PROGRESS)
                .build();
		assertEquals(Setup.MINIMUM_BOARD_LANE, match.board().maxLane());
		assertEquals(Setup.MINIMUM_BOARD_PROGRESS, match.board().maxProgress());
	}

	@Test
	void adding_computer_players_adds_them_to_players_list()
	{
		Match match = setup
			.withHumanPlayers(2)
			.withComputerPlayers(
				new ClosedBot(1000, new MaximizeGain()),
				new ClosedBot(1001, new MaximizeGain()))
			.build();
		assertEquals(4, match.startingPlayerOrder().size());
	}

	@Test
	void after_shuffling_of_players_list_starting_player_is_first_in_list()
	{
		Match match = setup.withHumanPlayers(5).build();
		assertEquals(match.currentTurnID(), match.startingPlayerOrder().getFirst().getPlayerID());
	}

	@Test
	void adding_too_many_players_changes_the_board_maxLane()
	{
		Match match = setup.withBoard(Setup.MINIMUM_BOARD_LANE, Setup.MINIMUM_BOARD_PROGRESS)
                .withHumanPlayers(20)
                .build();
		assertEquals(match.startingPlayerOrder().size(), match.board().maxLane());
	}

	@Test
	void when_adding_human_players_by_amount_they_will_have_ascending_IDs_starting_at_1()
	{
		var expectedIDs = List.of(1, 2, 3);
		Match match = new Setup()
			.withHumanPlayers(3)
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.build();
		assertEquals(expectedIDs, match.allPlayers().stream().map(Player::getPlayerID).toList());
	}

	@Test
	void when_adding_computer_players_they_will_have_ascending_IDs_starting_at_1()
	{
		var expectedIDs = List.of(1, 2, 3);
		Match match = new Setup()
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.withComputerPlayers(
				new ClosedBot(0, new MaximizeGain()),
				new ClosedBot(0, new MaximizeGain()),
				new ClosedBot(0, new MaximizeGain()))
			.build();
		assertEquals(expectedIDs, match.allPlayers().stream().map(Player::getPlayerID).toList());
	}

	@Test
	void when_adding_human_players_by_amount_and_also_adding_computer_players_in_any_order_they_will_have_ascending_IDs_starting_at_1()
	{
		var expectedIDs = List.of(1, 2, 3, 4, 5, 6, 7, 8);
		Match match = new Setup()
			.withTurnOrderMixed(false)
			.withTurnOrderKeptTopToBottom(true)
			.withHumanPlayers(2) // 1, 2
			.withComputerPlayers(
				new ClosedBot(0, new MaximizeGain()), // 3
				new ClosedBot(0, new MaximizeGain())) // 4
			.withHumanPlayers(2) // 5, 6
			.withComputerPlayers(
				new ClosedBot(0, new MaximizeGain()), // 7
				new ClosedBot(0, new MaximizeGain())) // 8
			.build();
		assertEquals(expectedIDs, match.allPlayers().stream().map(Player::getPlayerID).toList());
	}
}
