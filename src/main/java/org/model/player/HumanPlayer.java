package org.model.player;

import org.model.cards.Card;
import org.model.match.Loadout;

import java.util.List;

public class HumanPlayer implements Player
{
    private final int playerID;
    private Loadout loadout;
    private String name = "NO_NAME";

	public HumanPlayer(int playerID, String name, Loadout loadout)
	{
		this.playerID = playerID;
		this.name = name;
		this.loadout = loadout;
	}

    public HumanPlayer(int playerID, Loadout loadout)
    {
        this.loadout = loadout;
        this.playerID = playerID;
    }

    public HumanPlayer(int playerID)
    {
        this.playerID = playerID;
    }

    public int getPlayerID()
    {
        return playerID;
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
