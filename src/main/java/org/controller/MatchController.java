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
    private final Executor botExecutor = new Executor();
    private final Caretaker matchCaretaker;

    private final IncompleteMove moveInProgress = new IncompleteMove();
    private List<Coordinate> possibleTargets2 = new ArrayList<>();

	private int processingDelay = 1000;

    private volatile boolean computerPlayerProcessing = false;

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
			Card locked = moveInProgress.lockedCard();
			Coordinate[] t = moveInProgress.targets;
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
            moveInProgress.lockInCard(chosenCard);
            moveInProgress.setPossibleTargets(chosenCard.possibleTargets(
                    match.board(),
                    match.currentPlayerPosition(),
                    match.currentPlayer())
            );

            if (moveInProgress.noPossibleTargetsExist())
            {
                moveInProgress.setNoPossibleTargets();
            }
            else
            {
                switch (chosenCard)
                {
                    case LayMines _ -> setAmountOfTargets(2);
                    case Ram _, Steer _, Hook _, Maneuver _
                            -> setAmountOfTargets(1);
                    default ->
                    {
                        // Cards that don't require a target: Forward, Forward2, Broadside L, Broadside R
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
        if(moveInProgress.noCardIsLocked() || moveInProgress.targets == null)
            return;
        if(moveInProgress.getTargetIndex() == moveInProgress.targets.length)
        {
            executeMove();
        }
    }

	private void setAmountOfTargets(int amount)
	{
		moveInProgress.targets = new Coordinate[amount];
		moveInProgress.setRequiredFields(moveInProgress.targets.length);
		notifyObservers(UIState.COORD);
	}

    public void setTarget(Coordinate target)
    {
        if(moveInProgress.noCardIsLocked())
        {
            return;
        }

        if (moveInProgress.isImpossibleToTarget(target))
        {
            return;
        }

        for (int i = 0; i < moveInProgress.targets.length && moveInProgress.targets.length > 1; i++)
        {
            // Remove the target, if changed mind (e.g., taking mine back)
            if(moveInProgress.targets[i] != null && moveInProgress.targets[i].equals(target))
            {
                moveInProgress.targets[i] = null;
                moveInProgress.targets = removeEmptyElements();
                moveInProgress.decrementTargetIndex();
                return;
            }
        }
        moveInProgress.targets[moveInProgress.getTargetIndex()] = target;
        if (moveInProgress.getTargetIndex() != moveInProgress.targets.length )
        {
            moveInProgress.incrementTargetIndex();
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
		Coordinate[] targetsCpy = new Coordinate[moveInProgress.targets.length];
		int indexCpy = 0;
		for (Coordinate target : moveInProgress.targets)
		{
			if (target != null)
			{
				targetsCpy[indexCpy++] = target;
			}
		}
		return targetsCpy;
	}


    Coordinate[] targets()
	{
		return moveInProgress.targets;
	}

    @Override
	public int targetIndex()
	{
		return moveInProgress.getTargetIndex();
	}

    @Override
	public void resetGUIParameters()
	{
		moveInProgress.removeLockedCard();
		moveInProgress.targets = null;
		moveInProgress.resetTargetIndex();
		moveInProgress.setNoFieldsRequired();
		moveInProgress.clearPossibleTargets();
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
		return moveInProgress.getPossibleTargets();
	}

    @Override
	public int requiredFields()
	{
		return moveInProgress.getRequiredFields();
	}

    @Override
    public Card lockedCard()
    {
        return moveInProgress.lockedCard();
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