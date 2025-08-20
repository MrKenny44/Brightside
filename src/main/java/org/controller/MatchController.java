package org.controller;

import org.memento.Caretaker;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.entities.Ship;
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
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * <p>MatchController nimmt Player Inputs entgegen, steuert das {@link Match} und liefert interne
 * Informationen an die grafische Oberfläche.</p>
 */
public class MatchController
{
	private final Match match;
	private final Executor botExecutor = new Executor();
	private final Caretaker matchCaretaker;

	private IncompleteMove moveInProgress = new IncompleteMove();

	private int processingDelay = 1000;

	private volatile boolean computerPlayerProcessing = false;
	private volatile boolean checkingPlayer = false;

	List<MatchObserver> observers = new ArrayList<>();

	public MatchController(Match match)
	{
		this.match = match;
		this.matchCaretaker = new Caretaker(match);
	}

	public void registerObserver(MatchObserver observer)
	{
		observers.add(observer);
	}

	public void removeObserver(MatchObserver observer)
	{
		observers.remove(observer);
	}

	public void notifyObservers(UIState uiState)
	{
		for (MatchObserver observer : observers)
		{
			observer.update(uiState);
		}
	}

	public void checkAndHandleNextPlayer()
	{
		checkingPlayer = true;
		computerPlayerProcessing = false;
		if (match.isRunning())
		{
			if (currentPlayerIsComputer() && !computerPlayerProcessing)
			{
				notifyObservers(UIState.COMPUTING);
				computerPlayerProcessing = true;
				botExecutor.schedule(this::handleComputerPlayer,
					processingDelay,
					TimeUnit.MILLISECONDS);
			}
			else
			{
				checkingPlayer = false;
				notifyObservers(UIState.IDLE);
			}
		}
		else
		{
			botExecutor.shutdown();
		}

	}

	private void executeMove()
	{
		if (!match.isRunning())
		{
			return;
		}

		var playedCard = moveInProgress.chosenCard();
		if (playedCard.isEmpty())
		{
			return;
		}

		Coordinate[] targetsOfMove = moveInProgress.targets();
		resetMoveInProgress();
		MoveFactory moveFactory = new MoveFactory();
		Move produced = moveFactory.produceMove(playedCard.get(), targetsOfMove);
		match.findPlayerInActives(match.currentTurn()).loadout().playCard(playedCard.get());
		int numberPlayersBefore = match.activePlayers().size();
		boolean winning = match.executeMove(produced);
		notifyObservers(UIState.IDLE);
		if (somePlayerWon(numberPlayersBefore))
		{
			matchCaretaker.saveState(match);
			if (winning)
			{
				checkAndHandleNextPlayer();
			}
		}
	}

	void executeMove(Move move)
	{
		match.executeMove(move);
	}

	private boolean somePlayerWon(int numberPlayersBefore)
	{
		return match.activePlayers().size() != numberPlayersBefore;
	}

	public void chooseCardAndExecuteIfReady(Card chosenCard)
	{
		if (!match.isRunning())
		{
			return;
		}

		moveInProgress.chooseCard(chosenCard, match);

		if (moveInProgress.isNowComplete())
		{
			executeMove();
		}
		else
		{
			notifyObservers(UIState.COORD);
		}
	}

	public void chooseTargetAndExecuteMoveIfReady(Coordinate target)
	{
		moveInProgress.setOrUnsetTarget(target);

		if (moveInProgress.isNowComplete())
		{
			executeMove();
		}
		else
		{
			notifyObservers(UIState.COORD);
		}
	}

	Coordinate[] targets()
	{
		return moveInProgress.targets();
	}

	public int stillRequiredTargets()
	{
		return moveInProgress.stillRequiredTargets();
	}

	public void resetMoveInProgress()
	{
		moveInProgress = new IncompleteMove();
	}

	int rounds()
	{
		return match.numberRounds();
	}

	public void endTurn()
	{
		match.endTurn();
		resetMoveInProgress();
		if (getMatch().isRunning())
		{
			matchCaretaker.saveState(match);
		}
		checkAndHandleNextPlayer();
	}

	private void handleComputerPlayer()
	{
		checkingPlayer = false;
		//computerPlayerProcessing = true;
		List<CardMoveRelation> selectedComputerMoves = selectMoves();
		for (CardMoveRelation relation : selectedComputerMoves)
		{
			currentPlayer().loadout().playCard(findEquivalentCard(relation.card()));
			boolean winning = match.executeMove(relation.move());
			notifyObservers(UIState.DELAY);
			if (winning && match.isRunning())
			{
				matchCaretaker.saveState(match);
				//computerPlayerProcessing = false;
				checkAndHandleNextPlayer();
				return;
			}
		}
		//computerPlayerProcessing = false;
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
			if (c.getClass().equals(played.getClass()))
			{
				return c;
			}
		}
		return null;
	}

	public void resetTurn()
	{
		matchCaretaker.restoreState(match);
		resetMoveInProgress();
		notifyObservers(UIState.IDLE);
	}

	public HashMap<Coordinate, Entity> board()
	{
		return match.board().boardLayout();
	}

	public Player currentPlayer()
	{
		return match.findPlayerInActives(match.currentTurn());
	}

	public List<Card> currentHand()
	{
		return match.findPlayerInActives(match.currentTurn()).loadout().hand();
	}

	private Match getMatch()
	{
		return match;
	}

	public List<Coordinate> possibleTargetsForCard(Card card)
	{
		return card.possibleTargets(
			match.board(),
			match.currentPlayerPosition(),
			match.currentTurn());
	}

	public List<Coordinate> possibleTargets()
	{
		return moveInProgress
			.chosenCard()
			.map(
				card ->
					card.possibleTargets(
						match.board(),
						match.currentPlayerPosition(),
						match.currentTurn()))
			.orElse(new ArrayList<>(0));
	}

	public boolean moveInProgressIsImpossible()
	{
		return possibleTargets().size() < moveInProgress.totalRequiredTargets();
	}

	public Optional<Card> chosenCard()
	{
		return moveInProgress.chosenCard();
	}

	public boolean isGameOver()
	{
		return !match.isRunning();
	}

	public List<Integer> winners()
	{
		return match.board().winners();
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

	public boolean computerPlayerIsProcessing()
	{
		return computerPlayerProcessing;
	}

	public boolean playerIsBeingChecked()
	{
		return checkingPlayer;
	}

	public void pauseMatch()
	{
		match.setRunning(false);
	}

	public void setProcessingDelay(int delay)
	{
		this.processingDelay = delay;
	}

	public List<Integer> activePlayers()
	{
		return match.activePlayers();
	}

	public int maxLane()
	{
		return match.maxLane();
	}

	public int maxProgress()
	{
		return match.maxProgress();
	}

	public boolean saveMatch(Persistence repo, String matchIdentification)
	{
		return repo.save(matchIdentification, match);
	}

	public BoardStatistics boardStatistics()
	{
		return match.boardStatistics();
	}

	public Coordinate currentPlayerPosition()
	{
		return match.currentPlayerPosition();
	}

	void placeEntity(Coordinate position, Entity entity)
	{
		match.placeEntity(position, entity);
	}

	int currentTurn()
	{
		return match.currentTurn();
	}
}