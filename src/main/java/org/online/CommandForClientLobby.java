package org.online;

public sealed interface CommandForClientLobby
	permits
		CommandToAssignID,
		CommandToUpdatePlayerList,
		CommandToStartMatch
{
}
