package org.controller;

import org.memento.Caretaker;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.*;
import org.model.cards.*;
import org.model.player.strategy.CardMoveRelation;
import org.observer.MatchObserver;
import org.observer.ObserverSubject;
import org.observer.UIState;
import org.saveload.Persistence;
import org.util.StopwatchUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * <p>MatchController nimmt Player Inputs entgegen, steuert das {@link Match} und liefert interne
 * Informationen an die grafische Oberfläche.</p>
 *
 * <p>Die Klasse ist Teil des <strong>Observer Patterns</strong>. Als {@link ObserverSubject}
 * verwaltet diese Klasse die {@link MatchObserver}. Dahingehend registrieren sich Observer bei dem
 * MatchController wodurch sie bei Änderungen des internen Zustands benachrichtigt und automatisch
 * aktualisiert werden.</p>
 */
public class MatchController implements ObserverSubject
{
	private final Match match;
	private final Executor botExecutor = new Executor();
	private boolean isPaused = false;
	private final Caretaker matchCaretaker;

	private IncompleteMove ongoingMove = new IncompleteMove();

	private int botSchedulingDelay = 1000;

	private volatile boolean computerPlayerProcessing = false;
	private volatile boolean checkingPlayer = false;

	List<MatchObserver> observers = new ArrayList<>();

	public MatchController(Match match)
	{
		this.match = match;
		this.matchCaretaker = new Caretaker(match);
	}

	public MatchController(Match match, int botSchedulingDelay)
	{
		this(match);
		this.botSchedulingDelay = botSchedulingDelay;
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
	public void notifyObservers(UIState uiState)
	{
		for (MatchObserver observer : observers)
		{
			observer.update(uiState);
		}
	}

	public void startMatch()
	{
		checkAndHandleNextPlayer();
	}

	private void checkAndHandleNextPlayer()
	{
		checkingPlayer = true;
		computerPlayerProcessing = false;
		if(isPaused ||  isGameOver())
		{
			botExecutor.shutdown();
		}
		else
		{
			if (currentPlayerIsComputer() && !computerPlayerProcessing)
			{
				notifyObservers(UIState.COMPUTING);
				computerPlayerProcessing = true;
				botExecutor.schedule(this::handleComputerPlayer,
					botSchedulingDelay,
					TimeUnit.MILLISECONDS);

			}
			else
			{
				checkingPlayer = false;
				notifyObservers(UIState.IDLE);
			}
		}
	}

	private void executeMove()
	{
		if(isPaused)
		{
			return;
		}

		var playedCard = ongoingMove.chosenCard();

		if(playedCard.isEmpty())
		{
			return;
		}

		Coordinate[] targetsOfMove = ongoingMove.targets();
		match.currentPlayerPlayCard(playedCard.get(), targetsOfMove);
		resetOngoingMove();

		notifyObservers(UIState.IDLE);

		if(match.currentPlayerHasWon())
		{
			match.endTurn();
			matchCaretaker.saveState(match);
			checkAndHandleNextPlayer();
		}
	}

	public void chooseCardAndExecuteIfReady(Card chosenCard)
	{
		if(isPaused)
		{
			return;
		}

		ongoingMove.chooseCard(chosenCard, match);

		if (ongoingMove.isNowComplete())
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
		ongoingMove.setOrUnsetTarget(target);

		if (ongoingMove.isNowComplete())
		{
			executeMove();
		}
		else
		{
			notifyObservers(UIState.COORD);
		}
	}

	@Deprecated
	Coordinate[] targets()
	{
		return ongoingMove.targets();
	}

	public int stillRequiredTargets()
	{
		return ongoingMove.stillRequiredTargets();
	}

	public void resetOngoingMove()
	{
		ongoingMove = new IncompleteMove();
	}

	public void endTurn()
	{
		if(isPaused)
		{
			return;
		}
		match.endTurn();
		resetOngoingMove();
		matchCaretaker.saveState(match);
		checkAndHandleNextPlayer();
	}

	// Playing cards should be the concern of the Match.
	// The part of this that is not observer notifications, saving, or scheduling,
	// should not be here.
	@Deprecated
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
			if (winning && !match.isOver())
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
		StopwatchUtils.TimedResult<List<CardMoveRelation>> tr
			= StopwatchUtils.time(() -> ((ComputerPlayer) currentPlayer()).getOptimalMoves(match));
		List<CardMoveRelation> selectedComputerMoves = tr.result();
		if(selectedComputerMoves.isEmpty())
		{
			match.boardStatistics().incrementInactiveTurns(currentPlayer().getPlayerID());
		}
		match.boardStatistics()
			.collectProcessingTime(currentPlayer().getPlayerID(), tr.millis());
		return selectedComputerMoves;
	}

	// If it becomes necessary to find a card in a bot's hand, that is _like_ a given card
	// - but not identical - then that should go in loadout
	@Deprecated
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
		resetOngoingMove();
		notifyObservers(UIState.IDLE);
	}

	public HashMap<Coordinate, Entity> board()
	{
		return match.board().boardLayout();
	}

	public Player currentPlayer()
	{
		return match.activePlayerByID(match.currentTurn());
	}

	// Callers should just call currentPlayer().hand()
	@Deprecated
	public List<Card> currentHand()
	{
		return match.activePlayerByID(match.currentTurn()).loadout().hand();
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
		return ongoingMove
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
		return possibleTargets().size() < ongoingMove.totalRequiredTargets();
	}

	public Optional<Card> chosenCard()
	{
		return ongoingMove.chosenCard();
	}

	public boolean isGameOver()
	{
		return match.isOver();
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
		return currentPlayer().isHuman();
	}

	public boolean currentPlayerIsComputer()
	{
		return currentPlayer().isComputer();
	}

	public int findPlayerIndex(int id)
	{
		return match.players().indexOf(match.activePlayerByID(id));
	}

	public int findPlayerIndex(Player player)
	{
		return match.players().indexOf(player);
	}

	public Player activePlayerByID(int id)
	{
		return match.activePlayerByID(id);
	}

	public boolean computerPlayerIsProcessing()
	{
		return computerPlayerProcessing;
	}
	
	// If only the tests need to know this, then no one needs to know this.
	// These guard flags look like a haphazard synchronization lock anyway.
	@Deprecated
	boolean playerIsBeingChecked()
	{
		return checkingPlayer;
	}

	public void pauseMatch()
	{
		isPaused = true;
	}

	public List<Integer> allActivePlayerIDs()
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