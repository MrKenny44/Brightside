package org.online;

import org.model.board.Coordinate;
import org.model.cards.Card;

public record CommandToMakeMove(Card playedCard, Coordinate[] targets) implements CommandForHost
{}
