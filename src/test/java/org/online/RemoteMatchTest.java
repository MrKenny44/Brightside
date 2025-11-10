package org.online;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.match.Setup;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.InMemoryConnection;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RemoteMatchTest
{
	private Match match;

	// Client macht gültigen Zug, übernimmt Host?
	// Client macht einen ungültigen Zug, blockiert Host?
	// Client macht gültigen Zug, ändert sich Zustand von Client durch Host?
	// Spiel beendet, bekommen alle Teilnehmer es mit?
	// Zug beendet, wechsel zum nächsten Spieler?
	// Wiederherstellen funktioniert nicht bei einem nicht lokalen Spiel!!!!!!!!!!

	// Host gibt Start vor, übernimmt Client?

	@BeforeEach
	void setUp()
	{
		match = new Setup().withRockSpawner(new InactiveRockSpawner())
			.withBoard(5,5)
			.withStartingCards(List.of(new ForwardOne()))
			.withHumanPlayers(2)
			.build();
	}

	@Test
	void when_the_host_starts_a_match_the_connected_client_has_the_same_state()
	{
		testHostAndClient(
			(_, _) -> {},
			(host, client) ->
			{
				assertEquals(host.activePlayers(), client.activePlayers());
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
			(host, _) ->
				host.currentPlayerPlayCard(new ForwardOne(), targets),
			(_, client) ->
			{
				assertTrue(client.shipAtCoordinate(previousPosition).isEmpty());
				assertTrue(client.shipAtCoordinate(targetPosition).isPresent());
			}
		);
	}

	/*
	@Test
	void when_the_client_makes_a_move_while_its_their_turn_it_succeeds()
	{
		var previousPosition = match.coordinateOfPlayer(1);
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(host, client) ->
			{
				client.refreshRemote();
				host.endTurn();
				while(!client.hasTurn())
				{
					client.refreshRemote();
				}
				client.currentPlayerPlayCard(new ForwardOne(), targets);
			},
			(host, _) ->
			{

				assertTrue(host.shipAtCoordinate(previousPosition).isEmpty());
				assertTrue(host.shipAtCoordinate(targetPosition).isPresent());
			}
		);
	}

	*/

	@Test
	void when_the_client_makes_a_move_outside_of_its_turn_it_fails()
	{
		var previousPosition = match.coordinateOfPlayer(1);
		var targetPosition = previousPosition.plus(Direction.FORWARD);
		var targets = new Coordinate[]{targetPosition};

		testHostAndClient(
			(_, client) ->
			{
				client.refreshRemote();
				client.currentPlayerPlayCard(new ForwardOne(), targets);
			},
			(host, _) ->
			{

				assertTrue(host.shipAtCoordinate(previousPosition).isPresent());
				assertTrue(host.shipAtCoordinate(targetPosition).isEmpty());
			}
		);
	}


	private void testHostAndClient(RemoteGameSequence sequence, RemoteGameSequence afterClosing)
	{
		var connections = InMemoryConnection.createPair();
		MatchProxy host = new HostMatch(match, connections.e1());
		MatchProxy client = new ClientMatch(connections.e2());

		try(client; host)
		{
			sequence.walkThrough(host, client);
		}
		catch(FaultyConnection _)
		{
			fail();
		}

		try
		{
			afterClosing.walkThrough(host, client);
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}
}


