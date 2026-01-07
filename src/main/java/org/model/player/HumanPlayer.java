package org.model.player;

import org.model.cards.Card;
import org.model.match.Loadout;

import java.util.List;

public class HumanPlayer implements Player
{
    private int playerID;
    private Loadout loadout;
    private String name;

	public HumanPlayer(int playerID, String name)
	{
		this.playerID = playerID;
		this.name = name;
	}

    public HumanPlayer(int playerID, Loadout loadout)
    {
    	this(playerID);
        this.loadout = loadout;
    }

    public HumanPlayer(int playerID)
    {
    	this(playerID, "Spieler " + playerID);
    }

    public int playerID()
    {
        return playerID;
    }

	@Override
	public void setPlayerID(int playerID)
	{
		this.playerID = playerID;
	}

	public Loadout loadout()
    {
        return loadout;
    }

    public void setLoadout(Loadout loadout)
    {
        this.loadout = loadout;
    }

    @Override
    public String name()
    {
        return name;
    }

    @Override
    public void setName(String name)
    {
        this.name = name;
    }

	@Override
	public void discardFromHand(Card card)
	{
		loadout.discardFromHand(card);
	}

	@Override
	public List<Card> hand()
	{
		return loadout.hand();
	}

	@Override
	public int handSize()
	{
		return loadout.handSize();
	}

	@Override
	public boolean isHolding(Card card)
	{
		return loadout.isHolding(card);
	}

	@Override
	public boolean isHuman()
	{
		return true;
	}

	@Override
	public boolean isComputer()
	{
		return false;
	}

}
