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
import org.observer.ObserverSubject;
import org.saveload.Persistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>MatchController nimmt Player Inputs entgegen, steuert das {@link Match} und liefert interne
 * Informationen an die grafische Oberfläche.</p>
 */
public class MatchController implements ObserverSubject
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

	public void checkAndHandleNextPlayer()
	{
		if(currentPlayerIsComputer() && !computerPlayerProcessing)
		{
			notifyObservers(UIState.COMPUTING);
			computerPlayerProcessing = true;
			botExecutor.schedule(this::handleComputerPlayer, 1000, TimeUnit.MILLISECONDS);
		}
		else
		{
			notifyObservers(UIState.IDLE);
		}
	}

	public void executeMove()
	{
		Card locked = lockedCard;
		Coordinate[] t = targets;
		resetGUIParameters();
		MoveFactory moveFactory = new MoveFactory();
        Move produced = moveFactory.produceMove(locked, t);
		match.findPlayerInActives(match.currentPlayer()).loadout().playCard(locked);
		int numberPlayersBefore = match.activePlayers().size();
        int currentPlayerIDBefore = match.currentPlayer();
		boolean winning = match.executeMove(produced);
        int currentPlayerIDAfter = match.currentPlayer();
		notifyObservers(UIState.IDLE);
		if(somePlayerWon(numberPlayersBefore))
		{
			matchCaretaker.saveState(match);
			if(winning)
			{
				checkAndHandleNextPlayer();
			}
		}
		if(isGameOver())
		{
			botExecutor.shutdown();
		}
	}

    private boolean playerMadeWinningMove(int IDBefore, int IDAfter)
    {
        return IDBefore != IDAfter;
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
						targets = new Coordinate[0];
						executeMove();
						requiredFields = 0;
					}
				}
			}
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
		if (targetIndex == targets.length - 1)
		{
			executeMove();
		}
		else
		{
			targetIndex++;
			notifyObservers(UIState.COORD);
		}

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


	public int targetIndex()
	{
		return targetIndex;
	}

	private void resetGUIParameters()
	{
		lockedCard = null;
		targets = null;
		targetIndex = 0;
		requiredFields = -1;
		possibleTargets.clear();
		hoverTargets.clear();
	}

	int rounds()
	{
		return match.numberRounds();
	}

	public void endTurn()
	{
		match.endTurn();
		resetGUIParameters();
		matchCaretaker.saveState(match);
		checkAndHandleNextPlayer();
	}

	private void handleComputerPlayer()
	{
		//double random = Math.random();
		//System.err.println("thread started " + random);
		List<CardMoveRelation> selectedComputerMoves
				= ((ComputerPlayer) currentPlayer()).getOptimalMoves(getMatch());
		for (CardMoveRelation relation : selectedComputerMoves)
		{
			currentPlayer().loadout().playCard(findEquivalentCard(relation.card()));
			boolean winning = match.executeMove(relation.move());
			notifyObservers(UIState.DELAY);
			if(winning && match.isRunning())
			{
				matchCaretaker.saveState(match);
				computerPlayerProcessing = false;
				//System.err.println("thread ended " + random + "\n");
				checkAndHandleNextPlayer();
				return;
			}
		}
		computerPlayerProcessing = false;
		if(getMatch().isRunning())
		{
			endTurn();
		}
		else
		{
			System.out.println("Winners List:");
			System.out.println(match.board().winners());
			for (int player : match.board().winners())
			{
				Player p = match.findPlayerInActives(player);
				if(p instanceof ComputerPlayer)
				{
					if (p instanceof ClosedBot)
					{
						System.out.println("Player " + player + " " + ((ClosedBot) p).strategy().getClass().getSimpleName());
					}
					if(p instanceof AdaptiveBot)
					{
						System.out.println("Player " + player + " " + ((AdaptiveBot) p).stateDecider().getClass().getSimpleName() + "\t " + ((AdaptiveBot) p).states());
					}
				}
				else
				{
					System.out.println("Player" + p + " Human");
				}
			}
		}
		//System.err.println("thread ended " + random + "\n");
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

	public void resetTurn()
	{
		matchCaretaker.restoreState(match);
		resetGUIParameters();
		notifyObservers(UIState.IDLE);
	}

	public boolean saveMatch(Persistence repo, String matchIdentification)
	{
		return repo.save(matchIdentification, match);
	}

	public HashMap<Coordinate, Entity> board()
	{
		return match.board().boardLayout();
	}

	public Player currentPlayer()
	{
		return match.findPlayerInActives(match.currentPlayer());
	}

	public List<Card> currentHand()
	{
		return match.findPlayerInActives(match.currentPlayer()).loadout().hand();
	}

	public Match getMatch()
	{
		return match;
	}

	public List<Coordinate> possibleTargets()
	{
		return possibleTargets;
	}

	public int requiredFields()
	{
		return requiredFields;
	}

	public boolean isGameOver()
	{
		return !match.isRunning();
	}

	public List<Integer> winners()
	{
		return match.board().winners();
	}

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

	public List<Coordinate> hoverTargets()
	{
		return hoverTargets;
	}

	public String getTranscript()
	{
		return match.getTranscript();
	}

	public boolean currentPlayerIsHuman()
	{
		return currentPlayer() instanceof HumanPlayer;
	}

	public boolean currentPlayerIsComputer()
	{
		return currentPlayer() instanceof ComputerPlayer;
	}

	public int findPlayerIndex(int id)
	{
		return match.players().indexOf(match.findPlayerByID(id));
	}

	public int findPlayerIndex(Player player)
	{
		return match.players().indexOf(player);
	}

	public Player findPlayerByID(int id)
	{
		return match.findPlayerByID(id);
	}

	public boolean isComputerPlayerProcessing()
	{
		return computerPlayerProcessing;
	}

}