package org.model.player;

import org.model.cards.Card;
import org.model.match.Loadout;
import org.model.match.Match;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.CardMoveRelation;
import org.util.UnderConstruction;

import java.util.List;

public class ClosedBot implements ComputerPlayer
{

    private int playerID;
    private Loadout loadout;
    private final BotStrategy strategy;
    private String name;

    public ClosedBot(int playerID, Loadout loadout, BotStrategy strategy)
    {
        this.playerID = playerID;
        this.loadout = loadout;
        this.strategy = strategy;
    }

    public ClosedBot(int playerID, BotStrategy strategy)
    {
        this.playerID = playerID;
        this.strategy = strategy;
    }

    public ClosedBot(BotStrategy strategy)
    {
        this.strategy = strategy;
    }

    @Override
    public int getPlayerID()
    {
        return playerID;
    }

    @Override
    public Loadout loadout()
    {
        return loadout;
    }

    @Override
    public void setLoadout(Loadout loadout)
    {
        this.loadout = loadout;
    }

    @Override
    public List<CardMoveRelation> getOptimalMoves(Match match)
    {
        return strategy.findOptimalMoveSequence(match);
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
		throw new UnderConstruction();
	}

	@Override
	public List<Card> hand()
	{
		throw new UnderConstruction();
	}

	@Override
	public int handSize()
	{
		throw new UnderConstruction();
	}

	@Override
	public boolean isHolding(Card playedCard)
	{
		throw new UnderConstruction();
	}

	@Override
	public boolean isHuman()
	{
		return true;
	}

	@Override
	public boolean isComputer()
	{
		return true;
	}

	@Override
    public void setID(int id)
    {
        this.playerID = id;
    }

    public BotStrategy strategy()
    {
        return strategy;
    }
}
