package org.model.player;

import org.model.moves.IncompleteMove;
import org.model.cards.Card;
import org.model.match.Loadout;
import org.model.match.Match;
import org.model.player.strategy.BotEstimation;
import org.model.player.strategy.BotStrategy;
import org.util.T2;

import java.util.List;

/**
 * <p>Bei dieser Klasse handelt es sich um eine Variante eines {@link ComputerPlayer}. Der
 * {@code ClosedBot} wendet über eine gesamte Partie hinweg durchgehend dieselbe Verhaltensstrategie
 * an.</p>
 *
 * <p>Diese Spieler Klasse verwendet das <strong>Strategy Entwurfsmuster</strong>: Die
 * {@link BotStrategy} im Feld {@link #strategy} repräsentiert die Spielweise dieses Gegners, und
 * Aufrufe an {@link #getOptimalMoves(Match)} werden dorthin weitergeleitet.</p>
 */
public class ClosedBot implements ComputerPlayer
{
    private int playerID;
    private Loadout loadout;
    private final BotStrategy strategy;
    private String name;

    public ClosedBot(int playerID, Loadout loadout, BotStrategy strategy)
    {
		this(playerID, strategy);
        this.loadout = loadout;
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
    public BotEstimation getOptimalMoves(Match match)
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

	@Override
    public void setID(int id)
    {
        this.playerID = id;
    }
}
