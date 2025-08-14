package org.model.match;

import com.google.gson.JsonElement;
import org.junit.jupiter.api.*;
import org.memento.MatchMemento;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.moves.ForwardMove;
import org.model.moves.RamMove;
import org.model.player.Player;

import static org.junit.jupiter.api.Assertions.*;

public class MatchTest
{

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
	void end_Turn_should_increase_NumberTurns()
	{
		int correct = (match.numberTurns() + 1) % match.activePlayers().size();
		match.endTurn();
		int numberAfter = match.numberTurns();
		assertEquals(correct, numberAfter);
	}

	@Test
	void end_Turn_Should_Go_To_Next_Player()
	{
		int player1 = match.currentPlayer();
		match.endTurn();
		int player2 = match.currentPlayer();
		assertNotEquals(player1, player2);
	}


	@Test
	void end_Last_Turn_should_increase_NumberRounds()
	{
		for(int i= 0; i<match.activePlayers().size();i++)
		{
			match.endTurn();
		}
		assertEquals(2,match.numberRounds());
	}

	@Test
	public void transcription_when_enabled_should_be_available_after_move()
	{
		match = new Setup().build().getMatch();
		match.executeMove(new ForwardMove(2));
		assertNotEquals("", match.getTranscript());
	}

	@Test
	public void loading_memento_should_return_correct_state()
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
		int activePLayer = match.currentPlayer();
		match.executeMove(new ForwardMove(match.board().maxProgress()));
		assertFalse(match.activePlayers().contains(activePLayer));
	}

	@Test
	public void when_all_players_but_one_become_winners_the_match_should_end()
	{
		while(match.activePlayers().size()!=1)
		{
			match.executeMove(new ForwardMove(match.board().maxProgress()));
		}
		assertFalse(match.isRunning());
	}


	@Test
	public void ramming_another_player_into_goal_should_let_them_win()
	{
		int player = match.currentPlayer();
		match.executeMove(new ForwardMove(match.board().maxProgress()-1));
		Coordinate player1 = match.currentPlayerPosition();
		match.endTurn();
		match.executeMove(new ForwardMove(match.board().maxProgress()-2));
		match.executeMove(new RamMove(player1));
		assertFalse(match.activePlayers().contains(player));
	}

	@Test
	void if_player_id_is_present_find_player_in_actives_finds_player()
	{
		Player actualPlayer = match.findPlayerInActives(match.currentPlayer());
		assertEquals(match.currentPlayer(), actualPlayer.getPlayerID());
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
		Player actualPlayer = match.findPlayerInActives(match.currentPlayer());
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
