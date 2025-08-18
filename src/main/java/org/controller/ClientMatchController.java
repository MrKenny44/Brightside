package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.Player;
import org.observer.MatchObserver;
import org.observer.UIState;
import org.util.UnderConstruction;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class ClientMatchController implements MatchProxy
{
    @Override
    public void chooseTargetAndExecuteMoveIfReady(Coordinate c)
    {
        throw new UnderConstruction();
    }

    @Override
    public void endTurn()
    {
        throw new UnderConstruction();
    }

    @Override
    public void resetTurn()
    {
        throw new UnderConstruction();
    }

    @Override
    public void pauseMatch()
    {
        throw new UnderConstruction();
    }

    @Override
    public void checkAndHandleNextPlayer()
    {
        throw new UnderConstruction();
    }

    @Override
    public void chooseCardAndExecuteIfReady(Card chosenCard)
    {
        throw new UnderConstruction();
    }

    @Override
    public boolean computerPlayerIsProcessing()
    {
        throw new UnderConstruction();
    }

    @Override
    public boolean currentPlayerIsHuman()
    {
        throw new UnderConstruction();
    }

    @Override
    public boolean isGameOver()
    {
        throw new UnderConstruction();
    }

    @Override
    public boolean moveInProgressIsImpossible()
    {
        throw new UnderConstruction();
    }

    @Override
    public Optional<Card> chosenCard()
    {
        throw new UnderConstruction();
    }

    @Override
    public int findPlayerIndex(int playerID)
    {
        throw new UnderConstruction();
    }

    @Override
    public int findPlayerIndex(Player playerByID)
    {
        throw new UnderConstruction();
    }

    @Override
    public String getTranscript()
    {
        throw new UnderConstruction();
    }

    @Override
    public Player currentPlayer()
    {
        throw new UnderConstruction();
    }

    @Override
    public Player findPlayerByID(int i)
    {
        throw new UnderConstruction();
    }

	@Override
	public List<Coordinate> possibleTargetsForCard(Card card)
	{
		throw new UnderConstruction();
	}

	@Override
    public List<Coordinate> possibleTargets()
    {
        throw new UnderConstruction();
    }

    @Override
    public List<Card> currentHand()
    {
        throw new UnderConstruction();
    }

    @Override
    public List<Integer> winners()
    {
        throw new UnderConstruction();
    }

    @Override
    public HashMap<Coordinate, Entity> board()
    {
        throw new UnderConstruction();
    }

    @Override
    public Match getMatch()
    {
        throw new UnderConstruction();
    }

    @Override
    public int stillRequiredTargets()
    {
        throw new UnderConstruction();
    }

    @Override
    public void resetMoveInProgress()
    {
        throw new UnderConstruction("Wird wahrscheinlich wieder aus Interface entfernt");
    }

    @Override
    public void registerObserver(MatchObserver observer)
    {
        throw new UnderConstruction();
    }

    @Override
    public void removeObserver(MatchObserver observer)
    {
        throw new UnderConstruction();
    }

    @Override
    public void notifyObservers(UIState UIState)
    {
        throw new UnderConstruction();
    }

    @Override
    public void close() throws Exception
    {
        throw new UnderConstruction();
    }
}
