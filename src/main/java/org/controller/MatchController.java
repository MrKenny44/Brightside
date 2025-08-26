package org.controller;

import org.memento.Caretaker;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.*;
import org.model.cards.*;
import org.observer.MatchObserver;
import org.observer.ObserverSubject;
import org.observer.UIState;
import org.saveload.Persistence;
import org.util.StopwatchUtils;

import java.util.*;
import java.util.concurrent.ScheduledFuture;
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
	private Optional<Card> hoveredCard = Optional.empty();

	private int botSchedulingDelayMS = 1000;

	private volatile boolean computerPlayerProcessing = false;

	List<MatchObserver> observers = new ArrayList<>();

	public MatchController(Match match)
	{
		this.match = match;
		this.matchCaretaker = new Caretaker(match);
	}

	public MatchController(Match match, int botSchedulingDelayMS)
	{
		this(match);
		this.botSchedulingDelayMS = botSchedulingDelayMS;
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
		computerPlayerProcessing = false;
		if(isPaused ||  isGameOver())
		{
			botExecutor.shutdown();
		}
		else
		{
			boardStatistics().ifPresent((stats) -> stats.incrementTurnsPlayed(currentTurn()));
			if (currentPlayerIsComputer())
			{
				notifyObservers(UIState.BOT_IS_COMPUTING);
				computerPlayerProcessing = true;
				//SwingUtilities.invokeLater(() -> botExecutor.schedule(this::handleComputerPlayer,
				//					botSchedulingDelayMS,
				//					TimeUnit.MILLISECONDS));

				botExecutor.schedule(this::handleComputerPlayer,
					botSchedulingDelayMS,
					TimeUnit.MILLISECONDS);
			}
			else
			{
				notifyObservers(UIState.PLAYER_IS_CHOOSING_ACTION);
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

		notifyObservers(UIState.PLAYER_IS_CHOOSING_ACTION);

		if(match.currentPlayerHasWon())
		{
			endTurn();
		}
	}

	public void chooseCardAndExecuteIfReady(Card chosenCard)
	{
		if(isPaused)
		{
			return;
		}

		stopHoveringCard();

		ongoingMove.chooseCard(chosenCard);

		if (ongoingMove.isNowComplete())
		{
			executeMove();
		}
		else
		{
			//TODO: should only notify if human player and if card is playable at all
			notifyObservers(UIState.PLAYER_IS_CHOOSING_TARGETS);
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
			notifyObservers(UIState.PLAYER_IS_CHOOSING_TARGETS);
		}
	}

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

	public void hoverCard(Card card)
	{
		hoveredCard = Optional.of(card);
	}

	public void stopHoveringCard()
	{
		hoveredCard = Optional.empty();
	}

	public void endTurn()
	{
		if(isPaused)
		{
			return;
		}
		match.endTurn();
		resetOngoingMove();
		if(isGameOver())
		{
			notifyObservers(UIState.MATCH_IS_OVER);
		}
		else
		{
			matchCaretaker.saveState(match);
		}
		checkAndHandleNextPlayer();
	}


	private void handleComputerPlayer()
	{
		List<IncompleteMove> selectedComputerMoves = selectComputerMoves();
		for (IncompleteMove move : selectedComputerMoves)
		{
			if(!match.currentPlayerHasWon())
			{
				Card equivalentCard = currentPlayer().loadout()
					.findEquivalentCard(move.chosenCard().orElseThrow());
				match.currentPlayerPlayCard(equivalentCard, move.targets());
				notifyObservers(UIState.BOT_IS_DELAYING_MOVE);
			}
		}
		endTurn();
	}

	private List<IncompleteMove> selectComputerMoves()
	{
		StopwatchUtils.TimedResult<List<IncompleteMove>> tr
			= StopwatchUtils.time(() -> ((ComputerPlayer) currentPlayer()).getOptimalMoves(match));
		List<IncompleteMove> selectedComputerMoves = tr.result();
		if(selectedComputerMoves.isEmpty())
		{
			boardStatistics().ifPresent((stats) -> stats.incrementInactiveTurns(currentTurn()));
		}
		boardStatistics().ifPresent((stats)
			-> stats.collectProcessingTime(currentTurn(), tr.millis()));
		return selectedComputerMoves;
	}


	public void resetTurn()
	{
		matchCaretaker.restoreState(match);
		resetOngoingMove();
		notifyObservers(UIState.PLAYER_IS_CHOOSING_ACTION);
	}

	public Map<Coordinate, Entity> board()
	{
		return match.board().boardLayout();
	}

	public Player currentPlayer()
	{
		return match.activePlayerByID(match.currentTurn());
	}

	public List<Card> currentHand()
	{
		return currentPlayer().hand();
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
		var chosenCard = ongoingMove.chosenCard();
		if(chosenCard.isPresent())
		{
			return chosenCard
				.get()
				.possibleTargets(
					match.board(),
					match.currentPlayerPosition(),
					match.currentTurn());
		}
		else if(hoveredCard.isPresent())
		{
			return hoveredCard
				.get()
				.possibleTargets(
					match.board(),
					match.currentPlayerPosition(),
					match.currentTurn());
		}
		else
		{
			return new ArrayList<>(0);
		}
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
		return match.transcribe();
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

	public Optional<BoardStatistics> boardStatistics()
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

	public int totalPlayerCount()
	{
		return match.players().size();
	}

	ScheduledFuture<?> botScheduledFuture()
	{
		return botExecutor.future();
	}

}