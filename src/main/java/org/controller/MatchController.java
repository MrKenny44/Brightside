package org.controller;

import org.de_serialization.DeSerializer;
import org.memento.Caretaker;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.moves.IncompleteMove;
import org.model.player.*;
import org.model.cards.*;
import org.online.LocalMatch;
import org.online.MatchProxy;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.Persistence;
import org.time.Timer;

import java.time.Clock;
import java.time.Duration;
import java.util.*;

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
public class MatchController implements AutoCloseable
{
	// The actual match being played:
	private final MatchProxy match;
	private boolean wasClosed = false;

	// Incomplete inputs from the users
	private IncompleteMove ongoingMove = new IncompleteMove();
	private Optional<Card> hoveredCard = Optional.empty();

	// Restoring of previous states:
	private final Persistence autoSave;
	private final Caretaker matchCaretaker;

	// Scheduling of bots
	private final Timer timeBetweenBotMoves;
	private List<IncompleteMove> scheduledBotMoves = new ArrayList<>();
	private static final int DEFAULT_TIME_BETWEEN_BOT_MOVES_MS = 2_000;
	private final BotWorker botWorker = new BotWorker();

	// Remote play
	private boolean encounteredConnectionIssue = false;

	/**
	* <p>Dieser Konstruktor ist Teil des <strong>Dependency Injection</strong> patterns. das Objekt,
	* durch das das automatische Speichern zu Spielzugbeginn umgesetzt wird, wird als Parameter
	* übergeben, nicht vorgeschrieben. So können insbesondere auch für Tests alternative
	* Implementierungen eingesetzt werden.</p>
	*/
	public MatchController(MatchProxy match, Persistence autoSave)
	{
		this.match = match;
		this.matchCaretaker = new Caretaker();
		match.saveState(matchCaretaker);
		this.autoSave = autoSave;
		match.save(autoSave);

		this.timeBetweenBotMoves
			= new Timer(
				Clock.systemUTC(),
				Duration.ofMillis(DEFAULT_TIME_BETWEEN_BOT_MOVES_MS));
	}

	/**
	* <p>Dieser Konstruktor ist Teil des <strong>Dependency Injection</strong> patterns. das Objekt,
	* durch das das automatische Speichern zu Spielzugbeginn umgesetzt wird, wird als Parameter
	* übergeben, nicht vorgeschrieben. So können insbesondere auch für Tests alternative
	* Implementierungen eingesetzt werden.</p>
	*/
	public MatchController(MatchProxy match, Persistence autoSave, int botSchedulingDelayMS)
	{
		this.match = match;

		this.matchCaretaker = new Caretaker();
		match.saveState(matchCaretaker);
		this.autoSave = autoSave;
		match.save(autoSave);

		this.timeBetweenBotMoves
			= new Timer(
				Clock.systemUTC(),
				Duration.ofMillis(botSchedulingDelayMS));
	}

	public MatchController(Match match, Persistence autoSave)
	{
		this(new LocalMatch(match), autoSave);
	}

	public MatchController(Match match, Persistence autoSave, int botSchedulingDelayMS)
	{
		this(new LocalMatch(match), autoSave, botSchedulingDelayMS);
	}

	public void startMatch()
	{
		System.out.println(new DeSerializer().serialize(match.allPlayers(), List.class));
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

	public void refreshRemote()
	{
		tryAndRecordConnectionIssues(() ->
		{
			match.refreshRemote();
			if(match.currentPlayerIsInactive())
			{
				endTurn();
			}
		});
	}

	public boolean isLocal()
	{
		return match.isLocal();
	}

	public boolean isKnownToBeStale()
	{
		return match.isKnownToBeStale();
	}

	public void refreshBots()
	{
		if(isMatchOver()
			|| currentPlayerIsHuman()
			|| botWorker.isProcessing()
			|| !timeBetweenBotMoves.isOver())
		{
			return;
		}
		else if(botWorker.isDone())
		{
			scheduledBotMoves = new ArrayList<>(botWorker.takeResults());
			refreshBots();
		}
		else if(!scheduledBotMoves.isEmpty())
		{
			var nextBotMove = scheduledBotMoves.removeFirst();

			tryAndRecordConnectionIssues(() ->
			{
				match.playCard(
					nextBotMove.chosenCard().orElseThrow(),
					nextBotMove.targets());

				if(match.currentPlayerIsInactive())
				{
					endTurn();
				}
			});

			timeBetweenBotMoves.restart();
		}
		else
		{
			endTurn();
		}
	}

	private void executeMove()
	{
		if(isMatchOver())
		{
			return;
		}

		var playedCard = ongoingMove.chosenCard();

		if(playedCard.isEmpty())
		{
			return;
		}

		Coordinate[] targetsOfMove = ongoingMove.targets();

		tryAndRecordConnectionIssues(() ->
			match.playCard(playedCard.get(), targetsOfMove)
		);

		if(match.currentPlayerIsInactive())
		{
			endTurn();
		}

		resetOngoingMove();
		stopHoveringCard();
	}

	public void chooseCardAndExecuteIfReady(Card chosenCard)
	{
		if(isMatchOver())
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

		if(ongoingMove.isNowComplete())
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

	public boolean hasTurn()
	{
		return match.hasTurn();
	}

	public boolean hasTurn(int playerID)
	{
		return match.hasTurn(playerID);
	}

	public void endTurn()
	{
		if(isMatchOver())
		{
			return;
		}

		resetOngoingMove();
		stopHoveringCard();

		tryAndRecordConnectionIssues(match::endTurn);

		scheduledBotMoves.clear();

		if(!isMatchOver())
		{
			match.saveState(matchCaretaker);
			match.save(autoSave);

			scheduleComputerPlayer();
		}
	}

	public void resetTurn()
	{
		match.restoreState(matchCaretaker);
		resetOngoingMove();
	}

	public Map<Coordinate, Entity> board()
	{
		return match.board().boardLayout();
	}

	public Player currentPlayer()
	{
		return match.currentPlayer();
	}

	public int currentTurnID()
	{
		return match.currentTurnID();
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
			match.currentTurnID());
	}

	public Optional<Card> chosenCard()
	{
		return ongoingMove.chosenCard();
	}

	public boolean isMatchOver()
	{
		return wasClosed || match.isOver();
	}

	public List<Integer> winnerIDs()
	{
		return match.winnerIDs();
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

	public int positionInStartingOrder(int id)
	{
		return match.positionInStartingOrder(id);
	}

	public List<Integer> allActivePlayerIDs()
	{
		return match.activePlayerIDs();
	}

	public int maxLane()
	{
		return match.maxLane();
	}

	public int maxProgress()
	{
		return match.maxProgress();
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
		return match.currentTurnID();
	}

	public int totalPlayerCount()
	{
		return match.totalPlayerCount();
	}

	/**
	* <p>Diese Methode ist Teil des <strong>Dependency Injection</strong> patterns. Statt dass hier
	* ein {@link Match} zurückgegeben und dann von einem {@link Persistence}-Objekt gespeichert
	* wird, wird die {@link Persistence} als Parameter übergeben.
	*/
	public boolean saveMatch(Persistence saveState)
	{
		return match.save(saveState);
	}

	public int numberRounds()
	{
		return match.numberRounds();
	}

	public List<Player> allPlayers()
	{
		return match.allPlayers();
	}

	@Override
	public void close()
	{
		wasClosed = true;
		botWorker.close();

		try
		{
			match.close();
		}
		catch(FaultyConnection _)
		{
			encounteredConnectionIssue = true;
		}
	}

	public boolean encounteredConnectionIssue()
	{
		return encounteredConnectionIssue;
	}

	private void tryAndRecordConnectionIssues(ConnectionDependentAction action)
	{
		try
		{
			action.run();
		}
		catch(FaultyConnection e)
		{
			encounteredConnectionIssue = true;
			close();
		}
	}

	@FunctionalInterface
	private interface ConnectionDependentAction
	{
		void run() throws FaultyConnection;
	}
}