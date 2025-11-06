package org.online;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.match.Match;
import org.model.match.Setup;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.InMemoryConnection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

class RemoteMatchTest
{
	Match match;

	// Host gibt Start vor, übernimmt Client?
	// Host macht Zug, übernimmt Client?
	// Client macht gültigen Zug, übernimmt Host?
	// Client macht einen ungültigen Zug, blockiert Host?
	// Client macht gültigen Zug, ändert sich Zustand von Client durch Host?
	// Spiel beendet, bekommen alle Teilnehmer es mit?
	// Zug beendet, wechsel zum nächsten Spieler?
	// Wiederherstellen funktioniert nicht bei einem nicht lokalen Spiel!!!!!!!!!!

	// Host gibt Start vor, übernimmt Client?
	@Test
	void when_the_host_starts_a_match_the_connected_client_has_the_same_state()
	{
		var connections = InMemoryConnection.createPair();
		MatchProxy host = new HostMatch(match, connections.e1());
		MatchProxy client = new ClientMatch(connections.e2());
		try(host; client)
		{
			client.refreshRemote();
		}
		catch(FaultyConnection _)
		{
			fail();
		}

		assertEquals(host.activePlayers(), client.activePlayers());
		assertEquals(host.maxLane(), client.maxLane());
	}

	@BeforeEach
	void setUp()
	{
		match = new Setup().withRockSpawner(new InactiveRockSpawner())
			.withBoard(5,5)
			.withHumanPlayers(3)
			.build();
	}
}
