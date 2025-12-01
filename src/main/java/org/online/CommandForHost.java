package org.online;

public sealed interface CommandForHost
	permits CommandToMakeMove, CommandToEndTurn
{}
