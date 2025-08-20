package org.model.player;

import org.model.cards.Card;
import org.model.match.Loadout;

import java.util.List;
import java.util.Optional;

public interface Player
{
    int getPlayerID();

    Loadout loadout();

    void setLoadout(Loadout loadout);

    String name();

    void setName(String name);

	void discardFromHand(Card card);

	List<Card> hand();

	int handSize();

	Optional<Card> handCard(int cardInHand);
}
