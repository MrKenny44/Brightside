package org.online;

public sealed interface CommandForHost
	permits
		CommandToPlayCard,
		CommandToEndTurn
{
	String assumptionHash();
}
