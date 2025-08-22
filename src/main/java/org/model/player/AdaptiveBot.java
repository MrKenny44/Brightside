package org.model.player;

import org.model.cards.Card;
import org.model.match.Loadout;
import org.model.match.Match;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.stateDecision.StateDecider;
import org.model.player.strategy.CardMoveRelation;

import java.util.List;

// As of now, this class is never instantiated.
// Why is that?
// Note: Is instantiated through bot config loader but without usage of constructor
@Deprecated
public class AdaptiveBot implements ComputerPlayer
{

    private int playerID;
    private Loadout loadout;
    private BotState state;
    private final StateDecider stateDeciderStrategy;
    private String name;

    public AdaptiveBot(int playerID, Loadout loadout, StateDecider stateDeciderStrategy)
    {
		this(playerID, stateDeciderStrategy);
        this.loadout = loadout;
    }

    public AdaptiveBot(int playerID, StateDecider stateDeciderStrategy)
    {
		this(stateDeciderStrategy);
        this.playerID = playerID;
    }

    public AdaptiveBot(StateDecider stateDeciderStrategy)
    {
        this.state = new GainState();
        this.stateDeciderStrategy = stateDeciderStrategy;
    }

    @Override
    public List<CardMoveRelation> getOptimalMoves(Match match)
    {
        decideState(match);
        return state.strategy().findOptimalMoveSequence(match);
    }

    private void decideState(Match match)
    {
        this.state = stateDeciderStrategy.decideOnState(match);
    }

	public StateDecider stateDecider()
	{
		return stateDeciderStrategy;
	}

	public List<BotState> states()
	{
		return stateDecider().states();
	}

    /**
     *
     * Umgebung
     * Hand
     * Eigene Spielposition
     *
     */

    @Override
    public void setID(int id)
    {
        this.playerID = id;
    }

    public BotState state()
    {
        return state;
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
	public boolean isHolding(Card playedCard)
	{
		return loadout.isHolding(playedCard);
	}

	@Override
	public boolean isHuman()
	{
		return false;
	}

	@Override
	public boolean isComputer()
	{
		return true;
	}


}
