package org.online;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.CheatSkipToFinishLine;
import org.model.moves.ForwardMove;
import org.model.moves.IncompleteMove;
import org.model.player.HumanPlayer;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.InMemoryConnection;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RemoteMatchTest
{
	private Match match;

	// TODO: Zurücksetzen und Speichern im Online-Spiel nicht erlauben

	@BeforeEach
	void setUp()
	{
		var startingPlayer = new HumanPlayer(1);
		match = new Setup().withRockSpawner(new InactiveRockSpawner())
			.withStartingCards(List.of(new ForwardOne()))
			.withHumanPlayers(List.of(startingPlayer, new HumanPlayer(2)))
			.withStartingPlayer(startingPlayer)
			.withTurnOrderKeptTopToBottom(true)
			.withTurnOrderMixed(false)
			.build();
	}

	@Test
	void when_the_host_starts_a_match_the_connected_client_has_the_same_state()
	{
		testHostAndClient(
			(host, client) ->
			{
				assertEquals(host.activePlayerIDs(), client.activePlayerIDs());
				assertEquals(host.maxLane(), client.maxLane());
			}
		);
	}

	@Test
	void when_the_host_makes_a_move_the_connected_client_updates_their_state()
	{
		var previousPosition = match.currentPlayerPosition();
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(host, client) ->
			{
				host.currentPlayerPlayCard(new ForwardOne(), targets);
				refreshAll(host, client);
				assertTrue(client.shipAtCoordinate(previousPosition).isEmpty());
				assertTrue(client.shipAtCoordinate(targetPosition).isPresent());
			}
		);
	}

	@Test
	void when_the_client_makes_a_move_outside_of_its_turn_it_fails()
	{
		var previousPosition = match.coordinateOfPlayer(2);
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(host, client) ->
			{
				client.currentPlayerPlayCard(new ForwardOne(), targets);
				refreshAll(host, client);
				assertTrue(host.shipAtCoordinate(previousPosition).isPresent());
				assertTrue(host.shipAtCoordinate(targetPosition).isEmpty());
			}
		);
	}

	@Test
	void when_the_client_tries_making_a_move_on_behalf_of_a_different_player_it_fails()
	{
		var previousPosition = match.coordinateOfPlayer(1);
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(host, client) ->
			{
				client.currentPlayerPlayCard(new ForwardOne(), targets);
				refreshAll(host, client);
				assertTrue(host.shipAtCoordinate(previousPosition).isPresent());
				assertTrue(host.shipAtCoordinate(targetPosition).isEmpty());
			}
		);
	}

	@Test
	void the_client_knows_when_it_is_their_turn()
	{
		testHostAndClient(
			(host, client) ->
			{
				assertFalse(client.hasTurn());
				host.endTurn();
				refreshAll(host, client);
				assertTrue(client.hasTurn());
			}
		);
	}

	@Test
	void when_the_client_makes_a_move_while_its_their_turn_it_succeeds()
	{
		var previousPosition = match.coordinateOfPlayer(2);
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(host, client) ->
			{
				host.endTurn();
				refreshAll(host, client);
				client.currentPlayerPlayCard(new ForwardOne(), targets);
				refreshAll(host, client);

				assertTrue(host.shipAtCoordinate(previousPosition).isEmpty());
				assertTrue(host.shipAtCoordinate(targetPosition).isPresent());
			}
		);
	}

	@Test
	void when_the_client_makes_a_move_while_its_their_turn_the_client_themselves_is_updated_by_the_host()
	{
		var previousPosition = match.coordinateOfPlayer(2);
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(host, client) ->
			{
				host.endTurn();
				refreshAll(host, client);
				client.currentPlayerPlayCard(new ForwardOne(), targets);
				refreshAll(host, client);

				assertTrue(client.shipAtCoordinate(previousPosition).isEmpty());
				assertTrue(client.shipAtCoordinate(targetPosition).isPresent());
			}
		);
	}

	@Test
	void the_host_knows_when_the_client_has_ended_their_turn()
	{
		testHostAndClient(
			(host, client) ->
			{
				host.endTurn();
				refreshAll(host, client);

				assertTrue(client.hasTurn());

				client.endTurn();
				refreshAll(host, client);

				assertTrue(host.hasTurn());
			}
		);
	}

	@Test
	void the_client_knows_when_the_match_ends()
	{
		testHostAndClient(
			(host, client) ->
			{
				host.executeCheatMove(new ForwardOne(), new CheatSkipToFinishLine());
				refreshAll(host, client);
				assertTrue(client.isOver());
			}
		);
	}

	@Test
	void when_a_client_makes_a_move_other_clients_states_are_updated()
	{
		var startingPlayer = new HumanPlayer(1);
		var matchOf3 = new Setup().withRockSpawner(new InactiveRockSpawner())
			.withStartingCards(List.of(new ForwardOne()))
			.withHumanPlayers(List.of(startingPlayer, new HumanPlayer(2), new HumanPlayer(3)))
			.withStartingPlayer(startingPlayer)
			.withTurnOrderKeptTopToBottom(true)
			.withTurnOrderMixed(false)
			.build();

		var player2Position = matchOf3.coordinateOfPlayer(2);
		var targetPosition = player2Position.plus(Direction.FORWARD);
		var target = new Coordinate[]{ targetPosition };

		var hostToClient2 = InMemoryConnection.createPair();
		var hostToClient3 = InMemoryConnection.createPair();

		try(
			MatchProxy host = new HostMatch(matchOf3, 1)
				.connectToClient(2, hostToClient2.e1())
				.connectToClient(3, hostToClient3.e1());
			MatchProxy client2 = new ClientMatch(2, hostToClient2.e2());
			MatchProxy client3 = new ClientMatch(3, hostToClient3.e2());
		)
		{
			host.endTurn();
			refreshAll(host, client2, client3);
			assertTrue(client2.hasTurn());
			client2.currentPlayerPlayCard(new ForwardOne(), target);
			refreshAll(host, client2, client3);
			assertTrue(client3.shipAtCoordinate(player2Position).isEmpty());
			assertTrue(client3.shipAtCoordinate(targetPosition).isPresent());
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}

	@Test
	void the_host_cannot_make_a_move_on_behalf_of_the_client()
	{
		testHostAndClient(
			(host, _) ->
			{
				host.endTurn();

				var clientPosition = host.currentPlayerPosition();
				var target = clientPosition.plus(Direction.FORWARD);

				host.currentPlayerPlayCard(new ForwardOne(), new Coordinate[]{target});

				assertTrue(host.shipAtCoordinate(clientPosition).isPresent());
				assertTrue(host.shipAtCoordinate(target).isEmpty());
			}
		);
	}

	@Test
	void the_host_cannot_cheat_on_behalf_of_the_client()
	{
		testHostAndClient(
			(host, _) ->
			{
				host.endTurn();

				var clientPosition = host.currentPlayerPosition();
				var target = clientPosition.plus(Direction.FORWARD);

				host.executeCheatMove(new ForwardOne(), new ForwardMove(1));

				assertTrue(host.shipAtCoordinate(clientPosition).isPresent());
				assertTrue(host.shipAtCoordinate(target).isEmpty());
			}
		);
	}

	private void refreshAll(MatchProxy... matchProxies) throws FaultyConnection
	{
		for(var proxy : matchProxies)
		{
			proxy.refreshRemote();
		}
	}

	private void testHostAndClient(RemoteGameSequence sequence)
	{
		var connections = InMemoryConnection.createPair();

		try(
			MatchProxy host = new HostMatch(match, 1).connectToClient(2, connections.e1());
			MatchProxy client = new ClientMatch(2, connections.e2())
		)
		{
			sequence.walkThrough(host, client);
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}
}


