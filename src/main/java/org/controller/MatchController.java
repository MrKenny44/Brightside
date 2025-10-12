package org.controller;

import org.memento.Caretaker;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.OngoingBoardStatistics;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.moves.IncompleteMove;
import org.model.player.*;
import org.model.cards.*;
import org.saveload.Persistence;
import org.time.Alarm;

import java.time.Clock;
import java.time.Duration;
import java.util.*;

// TODO: Remove Observer Pattern from javadoc, mention Dependency Injection (Persistence) instead.
/**
 * <p>MatchController nimmt Player Inputs entgegen, steuert das {@link Match} und liefert interne
 * Informationen an die grafische Oberfläche.</p>
 *
 * <p>Diese Klasse ist Teil des <strong>Dependency Injection</strong> patterns. Statt dass von der
 * Methode {@link #saveMatch(Persistence)} ein {@link Match} zurückgegeben und dann von einem
 * {@link Persistence}-Objekt gespeichert wird, wird die {@link Persistence} als Parameter
 * übergeben. Auch das Objekt, durch das das automatische Speichern zu Spielzugbeginn
 * umgesetzt wird, wird im Konstruktor festgelegt, nicht vorgeschrieben. So können insbesondere auch
 * für Tests alternative Implementierungen eingesetzt werden.</p>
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
	private static final int DEFAULT_TIME_BETWEEN_BOT_MOVES_MS = 2_000;
	private final BotWorker botWorker = new BotWorker();

	/**
	* <p>Dieser Konstruktor ist Teil des <strong>Dependency Injection</strong> patterns. das Objekt,
	* durch das das automatische Speichern zu Spielzugbeginn umgesetzt wird, wird als Parameter
	* übergeben, nicht vorgeschrieben. So können insbesondere auch für Tests alternative
	* Implementierungen eingesetzt werden.</p>
	*/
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

	/**
	* <p>Dieser Konstruktor ist Teil des <strong>Dependency Injection</strong> patterns. das Objekt,
	* durch das das automatische Speichern zu Spielzugbeginn umgesetzt wird, wird als Parameter
	* übergeben, nicht vorgeschrieben. So können insbesondere auch für Tests alternative
	* Implementierungen eingesetzt werden.</p>
	*/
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
			botWorker.startSelectingMoves(match);
			timeBetweenBotMoves.restart();
		}
	}

	public void refreshBots()
	{
		if(botWorker.isDone())
		{
			scheduledBotMoves = new ArrayList<>(botWorker.takeResults());
		}

		if(isMatchOver() || currentPlayerIsHuman() || botWorker.isProcessing())
		{
			return;
		}
		else if(isPaused)
		{
			timeBetweenBotMoves.restart();
		}
		else if(scheduledBotMoves.isEmpty())
		{
			endTurn();
		}
		else if(timeBetweenBotMoves.isOver())
		{
			var nextBotMove = scheduledBotMoves.removeFirst();

			match.currentPlayerPlayCard(
				nextBotMove.chosenCard().orElseThrow(),
				nextBotMove.targets());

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

	public int numberMoves()
	{
		return match.numberMoves();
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
			matchCaretaker.saveState(match);
			autoSave.save(match);
		}

		resetOngoingMove();
		stopHoveringCard();

		scheduledBotMoves.clear();
		scheduleComputerPlayer();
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

	/**
	* <p>Diese Methode ist Teil des <strong>Dependency Injection</strong> patterns. Statt dass hier
	* ein {@link Match} zurückgegeben und dann von einem {@link Persistence}-Objekt gespeichert
	* wird, wird die {@link Persistence} als Parameter übergeben.
	*/
	public boolean saveMatch(Persistence saveState)
	{
		return saveState.save(match);
	}

	public int numberTurns()
	{
		return match.numberTurns();
	}

	public int numberRounds()
	{
		return match.numberRounds();
	}
}