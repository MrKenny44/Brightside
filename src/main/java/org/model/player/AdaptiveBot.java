package org.model.player;

import org.model.match.MatchSimulation;
import org.model.cards.Card;
import org.model.match.Loadout;
import org.model.match.Match;
import org.model.moves.IncompleteMove;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state_decision.StateDecider;
import org.model.player.strategy.BotEstimation;
import org.model.player.strategy.move_search.MoveSearch;

import java.util.List;

/**
 * <p>Bei dieser Klasse handelt es sich um eine Variante eines {@link ComputerPlayer}, die über
 * eine Partie hinweg verschiedene Zustände annimmt, also zum Beispiel manchmal aggressiv spielt,
 * dann wieder defensiv.</p>
 *
 * Diese Spieler Klasse verwendet das {@link StateDecider} Interface, um ein Verhalten zu
 * realisieren, welches sich im Verlauf des Spiels ändert und somit adaptiv an bestimmte
 * Situationen auf dem Spielfeld anpassen kann.</p>
 *
 * <p>Diese Spieler Klasse verwendet das <strong>Strategy Entwurfsmuster</strong>: Der
 * {@link StateDecider} im Feld {@link #stateDeciderStrategy} repräsentiert das Muster, nach dem
 * sich die Spielweise dieses Gegners ändern soll.</p>
 */
public class AdaptiveBot implements ComputerPlayer
{
    private int playerID;
    private Loadout loadout;
    private BotState state;
    private final StateDecider stateDeciderStrategy;
    private String name;
	private final MoveSearch moveSearcher;

    public AdaptiveBot(StateDecider stateDeciderStrategy, MoveSearch moveSearcher)
    {
        this.state = new GainState();
        this.stateDeciderStrategy = stateDeciderStrategy;
		this.moveSearcher = moveSearcher;
    }

    @Override
    public BotEstimation getOptimalMoves(Match match)
    {
        decideState(match);
		MatchSimulation simulation = moveSearcher.simulationState(match);
		List<IncompleteMove> moveBase = moveSearcher.allPossiblesAt(simulation);
		return moveSearcher.optimalMoveSequence(state.strategy(), moveBase, simulation);
    }


	private void decideState(Match match)
    {
        this.state = stateDeciderStrategy.decideOnState(match);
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
