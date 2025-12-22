package org.online;

public sealed interface CommandForClient
	permits
		CommandToUpdateState,
		CommandToAssignID
{
}
