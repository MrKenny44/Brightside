package org.online;

import org.model.board.Coordinate;
import org.model.cards.Card;

public record CommandToPlayCard(Card playedCard, Coordinate[] targets, String assumptionHash)
	implements CommandForHost
{}
