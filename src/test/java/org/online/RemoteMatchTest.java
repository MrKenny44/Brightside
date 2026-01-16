package org.online;

import org.de_serialization.DeSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.ForwardOne;
import org.model.cards.LayMines;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.CheatSkipToFinishLine;
import org.model.moves.ForwardMove;
import org.model.player.HumanPlayer;
import org.online.rawnetwork.*;

import java.util.List;
import java.util.Optional;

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

	/*
	@Test
	void when_the_client_is_first_instantiated_without_a_fixed_ID_it_expects_to_be_assigned_one_by_the_host()
	{
		try
		{
			var deSerializer = new DeSerializer();

			var connections = InMemoryConnection.createPair();
			var aToB = connections.e1();
			var bToA = connections.e2();

			var idAssignment
				= deSerializer.serialize(new CommandToAssignID(400), CommandForClient.class);
			var stateUpdate
				= deSerializer.serialize(new CommandToUpdateState(match), CommandForClient.class);

			bToA.write(idAssignment);
			bToA.write(stateUpdate);

			// Have to send the messages before client's instantiation for this example.
			// Since it immediately starts waiting.
			var client = new ClientMatch("alice", aToB);

			assertEquals(400, client.ownID());

			client.close();
		}
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}

	@Test
	void when_the_client_is_first_instantiated_without_a_fixed_ID_they_request_one_with_a_hello_providing_their_desired_name()
	{
		try
		{
			var deSerializer = new DeSerializer();

			var connections = InMemoryConnection.createPair();
			var aToB = connections.e1();
			var bToA = connections.e2();

			var idAssignment
				= deSerializer.serialize(new CommandToAssignID(400), CommandForClient.class);
			var stateUpdate
				= deSerializer.serialize(new CommandToUpdateState(match), CommandForClient.class);

			bToA.write(idAssignment);
			bToA.write(stateUpdate);

			// Have to send the messages before client's instantiation for this example.
			// Since it immediately starts waiting.
			var client = new ClientMatch("alice", aToB);

			var receivedCommand
				= deSerializer.deserialize(bToA.read().orElseThrow().unwrapLine(), ClientHello.class);

			assertEquals("alice", receivedCommand.name());

			client.close();
		}
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}
	*/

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
				host.playCard(new ForwardOne(), targets);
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
				client.playCard(new ForwardOne(), targets);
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
				client.playCard(new ForwardOne(), targets);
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
				client.playCard(new ForwardOne(), targets);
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
				client.playCard(new ForwardOne(), targets);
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
			client2.playCard(new ForwardOne(), target);
			refreshAll(host, client2, client3);
			assertTrue(client3.shipAtCoordinate(player2Position).isEmpty());
			assertTrue(client3.shipAtCoordinate(targetPosition).isPresent());
		}
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}

	@Test
	void the_host_cannot_end_a_turn_on_behalf_of_the_client()
	{
		testHostAndClient(
			(host, _) ->
			{
				host.endTurn();
				host.endTurn();
				assertEquals(2, host.currentTurnID());
			}
		);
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

				host.playCard(new ForwardOne(), new Coordinate[]{target});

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

	@Test
	void when_the_client_tries_making_a_move_while_their_assumption_about_the_match_state_is_outdated_the_move_is_discarded()
	{
		testHostAndClient(
			(host, client) ->
			{
				// Here, the client makes their move before it is their turn,
				// which is invalid...
				host.playCard(new ForwardOne(), null);
				client.playCard(new ForwardOne(), null);
				host.endTurn();

				var clientPosition = host.currentPlayerPosition();
				var target = clientPosition.plus(Direction.FORWARD);

				// But when the host processes that move, the turn has changed:
				// The move has _become_ valid in the meantime.
				refreshAll(host, client);

				// Still, the move should not be made,
				// since the client was operating under a false assumption.
				assertTrue(host.shipAtCoordinate(clientPosition).isPresent());
				assertTrue(host.shipAtCoordinate(target).isEmpty());
			}
		);
	}

	@Test
	void when_the_client_tries_ending_their_turn_while_their_assumption_about_the_match_state_is_outdated_that_command_is_discarded()
	{
		testHostAndClient(
			(host, client) ->
			{
				host.endTurn();
				refreshAll(host, client);
				client.playCard(new ForwardOne(), null);
				// Without a refresh, the client can't know whether their move was actually made.
				// So they might try to end their turn based on a false assumption.
				client.endTurn();
				refreshAll(host, client);
				assertTrue(client.hasTurn());
			}
		);
	}

	@Test
	void when_the_client_closes_their_game_the_host_kicks_them_out()
	{
		testHostAndClient(
			(host, client) ->
			{
				client.close();
				refreshAll(host, client);
				assertFalse(host.activePlayerIDs().contains(2));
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
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}
}


