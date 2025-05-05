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

public class SetupTest
{

	Setup setup;
	List<Card> cards;

	@BeforeEach
	public void setUp()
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
	public void withBoard_should_return_correct_board_size()
	{
		setup.withBoard(Setup.minimumBoardLane,Setup.minimumBoardProgress);
		assertEquals(Setup.minimumBoardProgress, setup.board.maxProgress());
		assertEquals(Setup.minimumBoardLane, setup.board.maxLane());
	}

	@Test
	public void withCurrentPlayer_should_return_correct_player()
	{
		setup.withHumanPlayers(2).withStartingPlayer(setup.players.get(1));
		assertEquals(setup.currentPlayer, setup.players.get(1));
	}

	@Test
	public void withHumanPlayers_should_return_correct_player_amount()
	{
		setup.withHumanPlayers(3).build();
		assertEquals(3, setup.players.size());
	}

	@Test
	public void withCards_should_return_correct_card_set()
	{
		setup.withHumanPlayers(2).withCards(cards).build();
		assertEquals(5, setup.players.getFirst().loadout().getDiscardPile().size()
				+ setup.players.getFirst().loadout().hand().size()
				+ setup.players.getFirst().loadout().getDrawPile().size());
	}

	@Test
	public void given_negative_player_count_should_create_default_player_list()
	{
		setup.withHumanPlayers(-1).build();
		assertEquals(setup.board.maxLane(), setup.players.size());
	}

	@Test
	public void not_explicitly_calling_loadout_build()
	{
		setup.build();
		int loadoutSize = setup.currentPlayer.loadout().getDiscardPile().size()
				+ setup.currentPlayer.loadout().getDrawPile().size()
				+ setup.currentPlayer.loadout().getDiscardPile().size()
				+ setup.currentPlayer.loadout().hand().size();
		assertEquals(12, loadoutSize);
	}

	@Test
	public void building_with_transcription_should_initialize_transcription()
	{
		Match match = setup.build().getMatch();
		assertNotNull(match.getTranscript());
	}

	@Test
	public void board_with_maxLane_smaller_than_minimum_should_set_minimum()
	{
		int maxLane = 1;
		int maxProgress = 20;
		Match match = setup.withBoard(maxLane,maxProgress).build().getMatch();
		assertEquals(Setup.minimumBoardLane, match.board().maxLane());
		assertEquals(maxProgress, match.board().maxProgress());
	}

	@Test
	public void board_with_maxProgress_smaller_than_minimum_should_set_minimum()
	{
		int maxLane = 10;
		int maxProgress = 1;
		Match match = setup.withBoard(maxLane,maxProgress).build().getMatch();
		assertEquals(maxLane, match.board().maxLane());
		assertEquals(Setup.minimumBoardProgress, match.board().maxProgress());
	}

	@Test
	public void multiple_calls_of_with_players_should_increase_players_list()
	{
		Match match = setup.withHumanPlayers(3).withHumanPlayers(4).build().getMatch();
		assertEquals(7, match.players().size());
	}

	@Test
	public void multiple_calls_of_with_cards_should_set_last_call()
	{
		List<Card> cards1= List.of(new BroadsideLeft(), new Ram(), new ForwardOne(), new Maneuver(), new Hook());
		List<Card> cards2= List.of(new Steer(), new ForwardOne());
		Match match = setup.withCards(cards1).withCards(cards2).build().getMatch();
		assertEquals(cards2, match.cardSelection());
	}

	@Test
	public void multiple_calls_of_with_starting_player_should_set_last_call()
	{
		List<HumanPlayer> players = new ArrayList<>();
		HumanPlayer p = new HumanPlayer(42, new Loadout(List.of()));
		players.add(p);
		players.add(new HumanPlayer(43, new Loadout(List.of())));
		players.add(new HumanPlayer(44, new Loadout(List.of())));

		Match match = setup
				.withHumanPlayers(players)
				.withStartingPlayer(setup.players.get(1))
				.withStartingPlayer(p).build().getMatch();

		assertEquals(p.getPlayerID(), match.currentPlayer());
	}

	@Test
	public void multiple_calls_of_with_board_should_set_last_call()
	{
		Match match = setup.withBoard(7,20).withBoard(Setup.minimumBoardLane,Setup.minimumBoardProgress).build().getMatch();
		assertEquals(Setup.minimumBoardLane, match.board().maxLane());
		assertEquals(Setup.minimumBoardProgress, match.board().maxProgress());
	}

	@Test
	void adding_computer_players_adds_them_to_players_list()
	{
		List<ComputerPlayer> computerPlayers = new ArrayList<>();
		computerPlayers.add(new ClosedBot(1000, new MaximizeGain()));
		computerPlayers.add(new ClosedBot(1001, new MaximizeGain()));

		Match match = setup.withHumanPlayers(2).withComputerPlayers(computerPlayers).build().getMatch();
		assertEquals(4, match.players().size());
	}

	@Test
	void after_shuffling_of_players_list_starting_player_is_first_in_list()
	{
		Match match = setup.withHumanPlayers(5).build().getMatch();
		assertEquals(match.currentPlayer(), match.players().getFirst().getPlayerID());
	}

	@Test
	void adding_too_many_players_changes_the_board_maxLane()
	{
		Match match = setup.withBoard(Setup.minimumBoardLane, Setup.minimumBoardProgress).withHumanPlayers(20).build().getMatch();
		assertEquals(match.players().size(), match.board().maxLane());
	}
}
