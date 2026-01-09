package org.model.player;

import org.de_serialization.DeSerializer;
import org.model.cards.Card;
import org.model.match.Loadout;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.IncompleteMove;
import org.model.player.strategy.BotEstimation;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.move_search.MoveSearch;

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
	private MoveSearch moveSearcher;

    public ClosedBot(int playerID, Loadout loadout, BotStrategy strategy, MoveSearch moveSearcher)
    {
		this(playerID, strategy, moveSearcher);
        this.loadout = loadout;
    }

    public ClosedBot(int playerID, BotStrategy strategy, MoveSearch moveSearcher)
    {
		this(strategy, moveSearcher);
		this.playerID = playerID;

    }

    public ClosedBot(BotStrategy strategy, MoveSearch moveSearcher)
    {
		this(strategy);
		this.moveSearcher = moveSearcher;
    }

	public ClosedBot(BotStrategy strategy)
	{
		this.strategy = strategy;
	}

    @Override
    public int playerID()
    {
        return playerID;
    }

	@Override
	public void setPlayerID(int playerID)
	{
		this.playerID = playerID;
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
		MatchSimulation simulation = moveSearcher.simulationState(match);
		List<IncompleteMove> moveBase = moveSearcher.allPossiblesAt(simulation);
		return moveSearcher.optimalMoveSequence(strategy, moveBase, simulation);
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
