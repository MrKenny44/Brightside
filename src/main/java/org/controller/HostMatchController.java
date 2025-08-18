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

public class HostMatchController implements MatchProxy
{
    private final MatchController matchController;

    public HostMatchController(Match match)
    {
        matchController = new MatchController(match);
    }

    @Override
    public void chooseTargetAndExecuteMoveIfReady(Coordinate c)
    {
        matchController.chooseTargetAndExecuteMoveIfReady(c);
    }

    @Override
    public void endTurn()
    {
        matchController.endTurn();
    }

    @Override
    public void resetTurn()
    {
        matchController.resetTurn();
    }

    @Override
    public void pauseMatch()
    {
        matchController.pauseMatch();
    }

    @Override
    public void checkAndHandleNextPlayer()
    {
        matchController.checkAndHandleNextPlayer();
    }

    @Override
    public void chooseCardAndExecuteIfReady(Card chosenCard)
    {
        matchController.chooseCardAndExecuteIfReady(chosenCard);
    }

    @Override
    public boolean computerPlayerIsProcessing()
    {
        return matchController.computerPlayerIsProcessing();
    }

    @Override
    public boolean currentPlayerIsHuman()
    {
        return matchController.currentPlayerIsHuman();
    }

    @Override
    public boolean isGameOver()
    {
        return matchController.isGameOver();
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
        return matchController.findPlayerIndex(playerID);
    }

    @Override
    public int findPlayerIndex(Player playerByID)
    {
        return matchController.findPlayerIndex(playerByID);
    }

    @Override
    public String getTranscript()
    {
        return matchController.getTranscript();
    }

    @Override
    public Player currentPlayer()
    {
        return matchController.currentPlayer();
    }

    @Override
    public Player findPlayerByID(int i)
    {
        return matchController.findPlayerByID(i);
    }

	@Override
	public List<Coordinate> possibleTargetsForCard(Card card)
	{
		throw new UnderConstruction();
	}

	@Override
    public List<Coordinate> possibleTargets()
    {
        return matchController.possibleTargets();
    }

    @Override
    public List<Card> currentHand()
    {
        return matchController.currentHand();
    }

    @Override
    public List<Integer> winners()
    {
        return matchController.winners();
    }

    @Override
    public HashMap<Coordinate, Entity> board()
    {
        return matchController.board();
    }

    @Override
    public Match getMatch()
    {
        return matchController.getMatch();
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
        matchController.registerObserver(observer);
    }

    @Override
    public void removeObserver(MatchObserver observer)
    {
        matchController.removeObserver(observer);
    }

    @Override
    public void notifyObservers(UIState UIState)
    {
        matchController.notifyObservers(UIState);
    }

    @Override
    public void close() throws Exception
    {
    }

}
