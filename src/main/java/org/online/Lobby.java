package org.online;

import org.online.rawnetwork.FaultyConnection;

import java.util.List;

public sealed interface Lobby
	permits
		HostLobby,
		ClientLobby
{
	void refreshRemote() throws FaultyConnection;

	List<String> allPlayers();
}
