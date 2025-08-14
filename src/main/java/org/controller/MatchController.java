package org.controller;

import org.memento.Caretaker;
import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.*;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.cards.*;
import org.model.player.strategy.CardMoveRelation;
import org.observer.MatchObserver;
import org.observer.UIState;
import org.saveload.Persistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>MatchController nimmt Player Inputs entgegen, steuert das {@link Match} und liefert interne
 * Informationen an die grafische Oberfläche.</p>
 */
public class MatchController implements MatchProxy
{

	private final Match match;
	Card lockedCard = null;
	Coordinate[] targets = null;
	int targetIndex = 0;
	List<Coordinate> possibleTargets = new ArrayList<>();
	List<Coordinate> hoverTargets = new ArrayList<>();
	int requiredFields;
	Caretaker matchCaretaker;

	Executor botExecutor = new Executor();
	volatile boolean computerPlayerProcessing = false;
	int processingDelay = 1000;

	List<MatchObserver> observers = new ArrayList<>();

	public MatchController(Match match)
	{
		this.match = match;
		this.matchCaretaker = new Caretaker(match);
	}

	@Override
	public void registerObserver(MatchObserver observer)
	{
		observers.add(observer);
	}

	@Override
	public void removeObserver(MatchObserver observer)
	{
		observers.remove(observer);
	}

	@Override
	public void notifyObservers(UIState UIState)
	{
		for(MatchObserver observer : observers)
		{
			observer.update(UIState);
		}
	}

    @Override
	public void checkAndHandleNextPlayer()
	{
		if(match.isRunning())
		{
			if(currentPlayerIsComputer() && !computerPlayerProcessing)
			{
				notifyObservers(UIState.COMPUTING);
				computerPlayerProcessing = true;
				botExecutor.schedule(this::handleComputerPlayer,
						processingDelay,
						TimeUnit.MILLISECONDS);
			}
			else
			{
				notifyObservers(UIState.IDLE);
			}
		}
		else
		{
			botExecutor.shutdown();
			//match.boardStatistics().printStats();
			//printWinnersList();
		}

	}

	private void executeMove()
	{
		if(match.isRunning())
		{
			Card locked = lockedCard;
			Coordinate[] t = targets;
			resetGUIParameters();
			MoveFactory moveFactory = new MoveFactory();
			Move produced = moveFactory.produceMove(locked, t);
			match.findPlayerInActives(match.currentPlayer()).loadout().playCard(locked);
			int numberPlayersBefore = match.activePlayers().size();
			boolean winning = match.executeMove(produced);
			notifyObservers(UIState.IDLE);
			if(somePlayerWon(numberPlayersBefore))
			{
				matchCaretaker.saveState(match);
				if(winning)
				{
					checkAndHandleNextPlayer();
				}
			}
		}
	}

	private boolean somePlayerWon(int numberPlayersBefore)
	{
		return match.activePlayers().size() != numberPlayersBefore;
	}

    public void chooseCard(Card chosenCard)
    {
        if(match.isRunning())
        {
            resetGUIParameters();
            this.lockedCard = chosenCard;
            possibleTargets = chosenCard.possibleTargets(
                    match.board(),
                    match.currentPlayerPosition(),
                    match.currentPlayer()
            );

            if (possibleTargets.isEmpty())
            {
                requiredFields = -1; // Error: "No possible target"
            }
            else
            {
                switch (chosenCard)
                {
                    case LayMines _ -> setAmountOfTargets(2);
                    case Ram _, Steer _, Hook _, Maneuver _
                            -> setAmountOfTargets(1);
                    default ->
                    { // Forward, Forward2, Broadside L, Broadside R
						/*
						targets = new Coordinate[0];
						executeMove();
						requiredFields = 0;
						 */
                        setAmountOfTargets(0);
                    }
                }
            }
        }
    }

    @Override
	public void chooseCardAndExecute(Card chosenCard)
	{
        chooseCard(chosenCard);
        executeMoveIfReady();
	}

    public void executeMoveIfReady()
    {
        if(lockedCard == null || targets == null)
            return;
        if(targetIndex == targets.length)
        {
            executeMove();
        }
    }

	private void setAmountOfTargets(int amount)
	{
		targets = new Coordinate[amount];
		requiredFields = targets.length;
		notifyObservers(UIState.COORD);
	}

    public void setTarget(Coordinate target)
    {
        if(lockedCard == null)
        {
            return;
        }

        if (!possibleTargets.contains(target))
        {
            return;
        }

        for (int i = 0; i < targets.length && targets.length > 1; i++)
        {
            // Remove the target, if changed mind (e.g., taking mine back)
            if (targets[i] != null && targets[i].equals(target))
            {
                targets[i] = null;
                targets = removeEmptyElements();
                targetIndex--;
                return;
            }
        }
        this.targets[targetIndex] = target;
        if (targetIndex != targets.length )
        {
            targetIndex++;
            notifyObservers(UIState.COORD);
        }
    }

    @Override
	public void setTargetAndExecuteMove(Coordinate target)
	{
        setTarget(target);
        executeMoveIfReady();
	}

	private Coordinate[] removeEmptyElements()
	{
		Coordinate[] targetsCpy = new Coordinate[targets.length];
		int indexCpy = 0;
		for (Coordinate target : targets)
		{
			if (target != null)
			{
				targetsCpy[indexCpy++] = target;
			}
		}
		return targetsCpy;
	}

	Card lockedCard()
	{
		return lockedCard;
	}

	Coordinate[] targets()
	{
		return targets;
	}

    @Override
	public int targetIndex()
	{
		return targetIndex;
	}

	private void resetGUIParameters()
	{
		lockedCard = null;
		targets = null;
		targetIndex = 0;
		requiredFields = 0;
		possibleTargets.clear();
		hoverTargets.clear();
	}

	int rounds()
	{
		return match.numberRounds();
	}

    @Override
	public void endTurn()
	{
		match.endTurn();
		resetGUIParameters();
		if(getMatch().isRunning())
		{
			matchCaretaker.saveState(match);
		}
		checkAndHandleNextPlayer();
	}

	private void handleComputerPlayer()
	{
		List<CardMoveRelation> selectedComputerMoves = selectMoves();
		for (CardMoveRelation relation : selectedComputerMoves)
		{
			currentPlayer().loadout().playCard(findEquivalentCard(relation.card()));
			boolean winning = match.executeMove(relation.move());
			notifyObservers(UIState.DELAY);
			if(winning && match.isRunning())
			{
				matchCaretaker.saveState(match);
				computerPlayerProcessing = false;
				checkAndHandleNextPlayer();
				return;
			}
		}
		computerPlayerProcessing = false;
		endTurn();
	}

	private List<CardMoveRelation> selectMoves()
	{
		long startingTime = System.currentTimeMillis();
		List<CardMoveRelation> selectedComputerMoves
				= ((ComputerPlayer) currentPlayer()).getOptimalMoves(getMatch());
		long endingTime = System.currentTimeMillis();
		long processingTime = endingTime - startingTime;
		match.boardStatistics()
				.collectProcessingTime(currentPlayer().getPlayerID(), processingTime);
		return selectedComputerMoves;
	}

	private Card findEquivalentCard(Card played)
	{
		for (Card c : currentHand())
		{
			if(c.getClass().equals(played.getClass()))
			{
				return c;
			}
		}
		return null;
	}

    @Override
	public void resetTurn()
	{
		matchCaretaker.restoreState(match);
		resetGUIParameters();
		notifyObservers(UIState.IDLE);
	}

    @Override
    public boolean saveMatch(Persistence repo, String matchIdentification)
	{
		return repo.save(matchIdentification, match);
	}

    @Override
	public HashMap<Coordinate, Entity> board()
	{
		return match.board().boardLayout();
	}

    @Override
	public Player currentPlayer()
	{
		return match.findPlayerInActives(match.currentPlayer());
	}

    @Override
	public List<Card> currentHand()
	{
		return match.findPlayerInActives(match.currentPlayer()).loadout().hand();
	}

    @Override
	public Match getMatch()
	{
		return match;
	}

    @Override
	public List<Coordinate> possibleTargets()
	{
		return possibleTargets;
	}

    @Override
	public int requiredFields()
	{
		return requiredFields;
	}

    @Override
	public boolean isGameOver()
	{
		return !match.isRunning();
	}

    @Override
	public List<Integer> winners()
	{
		return match.board().winners();
	}

    @Override
	public void setHoverTargets(Card card)
	{
		if(lockedCard != null && card != null && !lockedCard.equals(card))
		{
			resetGUIParameters();
		}

		if(card != null)
		{
			this.hoverTargets
					= card.possibleTargets(
							match.board(),
							match.currentPlayerPosition(),
							match.currentPlayer());
		}
		else
		{
			this.hoverTargets.clear();
		}
	}

    @Override
	public List<Coordinate> hoverTargets()
	{
		return hoverTargets;
	}

    @Override
	public String getTranscript()
	{
		return match.getTranscript();
	}

    @Override
	public boolean currentPlayerIsHuman()
	{
		return currentPlayer() instanceof HumanPlayer;
	}

	public boolean currentPlayerIsComputer()
	{
		return currentPlayer() instanceof ComputerPlayer;
	}

    @Override
	public int findPlayerIndex(int id)
	{
		return match.players().indexOf(match.findPlayerByID(id));
	}

    @Override
	public int findPlayerIndex(Player player)
	{
		return match.players().indexOf(player);
	}

    @Override
	public Player findPlayerByID(int id)
	{
		return match.findPlayerByID(id);
	}

    @Override
	public boolean computerPlayerIsProcessing()
	{
		return computerPlayerProcessing;
	}

    @Override
	public void pauseMatch()
	{
		match.setRunning(false);
	}

	private void printWinnersList()
	{
		System.out.println("Gewinner-Liste:");
		int rank = 1;
		for (int player : match.board().winners())
		{
			Player p = match.findPlayerInActives(player);
			System.out.println("Platz " + rank++ + "\t"
					+ p.name()+ " (ID " + p.getPlayerID() + ")");
		}
		System.out.println("Loser: " + currentPlayer().name()
				+ " (ID " + currentPlayer().getPlayerID() + ")");
	}

    @Override
    public void close() throws Exception {

    }

	public void setProcessingDelay(int delay)
	{
		this.processingDelay = delay;
	}

}