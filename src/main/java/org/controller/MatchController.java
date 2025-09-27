package org.controller;

import org.memento.Caretaker;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.moves.IncompleteMove;
import org.model.player.*;
import org.model.cards.*;
import org.saveload.Persistence;
import org.time.Alarm;
import org.time.Stopwatch;

import java.time.Clock;
import java.time.Duration;
import java.util.*;

// TODO: Remove Observer Pattern from javadoc, mention Dependency Injection (Persistence) instead.
/**
 * <p>MatchController nimmt Player Inputs entgegen, steuert das {@link Match} und liefert interne
 * Informationen an die grafische Oberfläche.</p>
 *
 * <p>Die Klasse ist Teil des <strong>Observer Patterns</strong>. Als {@link ObserverSubject}
 * verwaltet diese Klasse die {@link MatchObserver}. Dahingehend registrieren sich Observer bei dem
 * MatchController wodurch sie bei Änderungen des internen Zustands benachrichtigt und automatisch
 * aktualisiert werden.</p>
 */
public class MatchController
{
	// The actual match being played:
	private final Match match;
	private boolean isPaused = false;

	// Incomplete inputs from the users
	private IncompleteMove ongoingMove = new IncompleteMove();
	private Optional<Card> hoveredCard = Optional.empty();

	// Restoring of previous states:
	private final Persistence autoSave;
	private final Caretaker matchCaretaker;

	// Scheduling of bots
	private final Alarm timeBetweenBotMoves;
	private List<IncompleteMove> scheduledBotMoves = new ArrayList<>();
	private static final int DEFAULT_TIME_BETWEEN_BOT_MOVES_MS = 1_000;

	public MatchController(Match match, Persistence autoSave)
	{
		this.match = match;

		this.matchCaretaker = new Caretaker(match);
		this.autoSave = autoSave;
		this.autoSave.save(match);

		this.timeBetweenBotMoves
			= new Alarm(
				Clock.systemUTC(),
				Duration.ofMillis(DEFAULT_TIME_BETWEEN_BOT_MOVES_MS));
	}

	public MatchController(Match match, Persistence autosave, int botSchedulingDelayMS)
	{
		this.match = match;

		this.matchCaretaker = new Caretaker(match);
		this.autoSave = autosave;
		this.autoSave.save(match);

		this.timeBetweenBotMoves
			= new Alarm(
				Clock.systemUTC(),
				Duration.ofMillis(botSchedulingDelayMS));
	}

	public void startMatch()
	{
		scheduleComputerPlayer();
	}

	private void scheduleComputerPlayer()
	{
		if(currentPlayerIsComputer())
		{
			scheduledBotMoves = selectComputerMoves();
			timeBetweenBotMoves.restart();
		}
	}

	public void refreshBots()
	{
		if(isMatchOver())
		{
			return;
		}

		if(isPaused)
		{
			timeBetweenBotMoves.restart();
			return;
		}

		if(!currentPlayerIsComputer())
		{
			return;
		}

		if(scheduledBotMoves.isEmpty())
		{
			timeBetweenBotMoves.restart();
			endTurn();
			return;
		}

		if(timeBetweenBotMoves.isOver())
		{
			var nextBotMove = scheduledBotMoves.removeFirst();
			var chosenCard = currentPlayer().loadout().findEquivalentCard(
				nextBotMove.chosenCard().orElseThrow()).orElseThrow();
			var chosenTargets = nextBotMove.targets();

			match.currentPlayerPlayCard(chosenCard, chosenTargets);

			timeBetweenBotMoves.restart();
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
		stopHoveringCard();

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

		ongoingMove.chooseCard(chosenCard);

		if (ongoingMove.isNowComplete())
		{
			executeMove();
		}
	}

	public void chooseTargetAndExecuteMoveIfReady(Coordinate target)
	{
		ongoingMove.setOrUnsetTarget(target);

		if (ongoingMove.isNowComplete())
		{
			executeMove();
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
		if(!isMatchOver())
		{
			autoSave.save(match);
		}

		resetOngoingMove();
		stopHoveringCard();
		if(!isMatchOver())
		{
			matchCaretaker.saveState(match);
		}

		scheduleComputerPlayer();
	}

	private List<IncompleteMove> selectComputerMoves()
	{
		Stopwatch.TimedResult<List<IncompleteMove>> tr
			= Stopwatch.time(() -> ((ComputerPlayer) currentPlayer()).getOptimalMoves(match));
		List<IncompleteMove> selectedComputerMoves = tr.result();
		if(selectedComputerMoves.isEmpty())
		{
			boardStatistics().ifPresent(stats -> stats.incrementInactiveTurns(currentTurn()));
		}
		boardStatistics().ifPresent(stats
			-> stats.collectProcessingTime(currentTurn(), tr.millis()));
		return selectedComputerMoves;
	}


	public void resetTurn()
	{
		matchCaretaker.restoreState(match);
		resetOngoingMove();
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

	public Optional<List<Coordinate>> possibleTargets()
	{
		var chosenCard = ongoingMove.chosenCard();
		return chosenCard
			.map(this::possibleTargetsForCard);
	}

	public Optional<List<Coordinate>> hoveredPossibleTargets()
	{
		return hoveredCard
			.map(this::possibleTargetsForCard);
	}

	private List<Coordinate> possibleTargetsForCard(Card card)
	{
		return card.possibleTargets(
			match.board(),
			match.currentPlayerPosition(),
			match.currentTurn());
	}

	public boolean moveInProgressIsImpossible()
	{
		if(possibleTargets().isPresent())
		{
			return possibleTargets().get().size() < ongoingMove.totalRequiredTargets();
		}
		else
		{
			return false;
		}
	}

	public Optional<Card> chosenCard()
	{
		return ongoingMove.chosenCard();
	}

	public boolean isMatchOver()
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

	public boolean saveMatch(Persistence saveState)
	{
		return saveState.save(match);
	}
}