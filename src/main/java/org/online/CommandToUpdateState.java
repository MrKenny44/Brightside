package org.online;

import org.model.match.Match;

public record CommandToUpdateState(Match state) implements CommandForClient
{}
