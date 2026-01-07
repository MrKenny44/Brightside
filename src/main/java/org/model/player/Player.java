package org.model.player;

import org.model.cards.Card;
import org.model.match.Loadout;

import java.util.List;

public interface Player
{
    int playerID();

    void setPlayerID(int playerID);

    Loadout loadout();

    void setLoadout(Loadout loadout);

    String name();

    void setName(String name);

	void discardFromHand(Card card);

	List<Card> hand();

	int handSize();

	boolean isHolding(Card playedCard);

	boolean isHuman();

	boolean isComputer();
}
