package org.model.match;

import org.de_serialization.DeSerializer;
import org.memento.Memento;
import org.memento.MatchMemento;
import org.memento.MementoOriginator;
import org.model.board.*;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.IncompleteMove;
import org.model.moves.Move;
import org.model.cards.*;
import org.model.moves.MoveFactory;
import org.model.player.ComputerPlayer;
import org.model.player.Player;
import org.model.player.strategy.BotEstimation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <p>Match verwaltet die {@link Player} und das {@link GameBoard}. In dem Zusammenhang ist Match
 * dafür verantwortlich, anzusagen, wann welcher Spieler dran ist und hält die Anzahl gespielter
 * Runden und Züge fest.</p>
 *
 * <p>Die Klasse ist Teil des <strong>Memento Entwurfsmusters</strong>: Agiert als Urheber und ist
 * somit dafür verantwortlich, neue {@link MatchMemento} Objekte zu erstellen und seinen Zustand an
 * diese zu übergeben sowie den Zustand aus diesen Objekten zu überschreiben. Dafür implementiert
 * Match das {@link MementoOriginator} Interface.</p>
 */
public class Match implements MementoOriginator
{
	private Board board;

	// In starting order
	private List<Player> allPlayers;
	// Index in allPlayers, not activePlayers. Allow MatchController to end the turn itself.
	private int currentPlayerIndex;
	// Indexes, not IDs.
	private List<Integer> activePlayers;
	private List<Integer> winners;
	private List<Integer> forfeitedPlayers;
	private List<Card> startingLoadout;

	private int numberRounds = 1;
	private int numberMoves = 1;

	private final MoveFactory moveFactory = new MoveFactory();

	public Match(
		List<Card> startingLoadout,
		List<Player> players,
		Board board,
		Player startingPlayer)
	{
		this.startingLoadout = startingLoadout;
		allPlayers = new ArrayList<>(players);
		activePlayers = new ArrayList<>(players.size());
		forfeitedPlayers = new ArrayList<>();

		for(int i=0; i<allPlayers.size(); i++)
		{
			activePlayers.add(i);
		}
		this.winners = new ArrayList<>(players.size());

		this.board = new TranscribingBoard(board);

		currentPlayerIndex = 0;

		for(int i=0; i<allPlayers.size(); i++)
		{
			if(allPlayers.get(i) == startingPlayer)
			{
				currentPlayerIndex = i;
			}
		}
	}

	public void executeCheatMove(Card card, Move move)
	{
		if(!isOver())
		{
			var boardAndWinners = board.makeMove(move, currentTurnID());
			board = boardAndWinners.e1();
			currentPlayer().discardFromHand(card);

			moveFromActiveToWinners(boardAndWinners.e2());

			numberMoves++;
			boardStatistics().incrementMovePlayedAndAddSequence(currentTurnID(), card, move);

			recordLastTurnStatsIfMatchOver();
		}
	}

	private void recordLastTurnStatsIfMatchOver()
	{
		if(isOver())
		{
			recordEndingTurnStats();
			boardStatistics().collectPlaceAtEndOfTurn(currentTurnID(), board, winners.size());
			boardStatistics().setFinalPlace(currentTurnID(), winnerIDs().size());
			boardStatistics().setFinalPlace(activePlayerIDs().getFirst(),
				winnerIDs().size() +1 );
		}
	}

	public int currentTurnID()
	{
		return allPlayers.get(currentPlayerIndex).playerID();
	}

	private void moveFromActiveToWinners(List<Integer> playerIDs)
	{
		for(int i=0; i<allPlayers.size(); i++)
		{
			if(playerIDs.contains(allPlayers.get(i).playerID()))
			{
				activePlayers.remove((Integer) i);
				winners.add(i);
			}
		}
	}

	private void moveFromActiveToForfeit(int playerID)
	{
		for(int i = 0; i <allPlayers.size(); i++)
		{
			if(allPlayers.get(i).playerID() == playerID)
			{
				activePlayers.remove((Integer) i);
				forfeitedPlayers.add(i);
			}
		}
	}

	public void endTurn()
	{
		if(!isOver())
		{
			currentPlayer().loadout().drawCards(Setup.DEFAULT_DRAW_AMOUNT);
			recordEndingTurnStats();

			if(!currentPlayerIsInactive())
			{
				boardStatistics().pushNew(currentTurnID());
				boardStatistics().setHandSize(currentTurnID(), currentPlayerHandSize());
			}

			do
			{
				currentPlayerIndex++;

				if(currentPlayerIndex >= allPlayers.size())
				{
					currentPlayerIndex = 0;
					board = board.driftMines();

					numberRounds++;
					boardStatistics().setLeadingRound(board(), winnerIDs().size());
				}
			}
			while(!activePlayers.contains(currentPlayerIndex));

		}
	}

	public void forfeit()
	{
		kick(currentTurnID());
	}

	public void kick(int playerID)
	{
		if(!isOver() && activePlayerIDs().contains(playerID))
		{
			moveFromActiveToForfeit(playerID);
			board.removeShip(playerID);
		}
	}

	public Coordinate currentPlayerPosition()
	{
		try
		{
			return board.findShip(currentTurnID()).e1();
		}
		catch(RuntimeException e)
		{
			// if player is not on board we assume he won
			return new Coordinate(board.maxLane(), board.maxProgress());
		}
	}

	public Board board()
	{
		return board;
	}

	public String transcribe()
	{
		return board.transcribe();
	}

	public int numberMoves()
	{
		return numberMoves;
	}

	public int numberRounds()
	{
		return numberRounds;
	}

	public int positionInStartingOrder(int playerID)
	{
		for(int i = 0; i < allPlayers.size(); i++)
		{
			if(allPlayers.get(i).playerID() == playerID)
			{
				return i;
			}
		}

		return 0;
	}

	public List<Player> startingPlayerOrder()
	{
		return allPlayers;
	}

	public int totalPlayerCount()
	{
		return allPlayers.size();
	}

	public List<Integer> activePlayerIDs()
	{
		return activePlayers.stream().map(index -> allPlayers.get(index).playerID()).toList();
	}

	public List<Integer> winnerIDs()
	{
		return winners.stream().map(index -> allPlayers.get(index).playerID()).toList();
	}

	public List<Card> startingLoadout()
	{
		return startingLoadout;
	}

	public boolean isOver()
	{
		return activePlayers.size() <= 1;
	}

	public BoardStatistics boardStatistics()
	{
		return board.boardStatistics();
	}

	/**
	 * Erstellt ein neues Memento Objekt und speichert seinen aktuellen Match Zustand in diesem.
	 *
	 * @return {@link MatchMemento} Objekt.
	 */
	public Memento stateInMemento()
	{
		var deSerializer = new DeSerializer();
		String matchJson = deSerializer.serialize(this, Match.class);
		MatchMemento memento = new MatchMemento();
		memento.setState(matchJson);
		return memento;
	}

	/**
	 * Stellt einen früheren Zustand aus einem Memento Objekt wieder her.
	 *
	 * @param memento Früherer Match Zustand.
	 */
	@Override
	public void stateFromMemento(Memento memento)
	{
		MatchMemento matchMemento = (MatchMemento) memento;
		var deSerializer = new DeSerializer();
		Match matchState = deSerializer.deserialize(matchMemento.getState(), Match.class);
		this.setCurrentPlayerIndex(matchState.currentPlayerIndex);
		this.setBoard(matchState.board);
		this.setAllPlayers(new ArrayList<>(matchState.allPlayers));
		this.setActivePlayers(new ArrayList<>(matchState.activePlayers));
		this.setWinners(new ArrayList<>(matchState.winners));
		this.setForfeitedPlayers(new ArrayList<>(matchState.forfeitedPlayers));
		this.setStartingLoadout(new ArrayList<>(matchState.startingLoadout));
		this.setNumberRounds(matchState.numberRounds());
		this.setNumberMoves(matchState.numberMoves());
	}

	private void setNumberMoves(int numberMoves)
	{
		this.numberMoves = numberMoves;
	}

	private void setCurrentPlayerIndex(int currentPlayerIndex)
	{
		this.currentPlayerIndex = currentPlayerIndex;
	}

	private void setBoard(Board board)
	{
		this.board = board;
	}

	private void setAllPlayers(List<Player> allPlayers)
	{
		this.allPlayers = allPlayers;
	}

	private void setActivePlayers(List<Integer> activePlayers)
	{
		this.activePlayers = activePlayers;
	}

	private void setForfeitedPlayers(List<Integer> forfeitedPlayers)
	{
		this.forfeitedPlayers = forfeitedPlayers;
	}

	private void setWinners(List<Integer> winners)
	{
		this.winners = winners;
	}

	private void setStartingLoadout(List<Card> startingLoadout)
	{
		this.startingLoadout = startingLoadout;
	}

	private void setNumberRounds(int numberRounds)
	{
		this.numberRounds = numberRounds;
	}

	public void currentPlayerPlayCard(Card playedCard, Coordinate[] targets)
	{
		if(isOver() || !currentPlayer().isHolding(playedCard))
		{
			return;
		}

		var move = moveFactory.produceMove(playedCard, targets);

		if(board.canMakeMove(move, currentTurnID()).isValid())
		{
			var boardAndWinners = board.makeMove(move, currentTurnID());
			board = boardAndWinners.e1();
			currentPlayer().discardFromHand(playedCard);

			moveFromActiveToWinners(boardAndWinners.e2());

			numberMoves++;
			boardStatistics().incrementMovePlayedAndAddSequence(currentTurnID(), playedCard, move);

			recordLastTurnStatsIfMatchOver();
		}
	}

	public List<IncompleteMove> selectBotMoves()
	{
		if(currentPlayer().isHuman())
		{
			return List.of();
		}
		else
		{
			BotEstimation botEstimation
				= ((ComputerPlayer) currentPlayer()).getOptimalMoves(this);
			List<IncompleteMove> botMoves = botEstimation.moveSequence();
			botEstimation.estimatedEndPosition().ifPresent(endPos ->
				boardStatistics().setExpectedPositionAtEndOfTurn(
					currentTurnID(), endPos)
			);
			botEstimation.score().ifPresent(score ->
				boardStatistics().setScore(currentTurnID(), score));
			return botMoves;
		}
	}

	public Optional<Ship> shipAtCoordinate(Coordinate coordinate)
	{
		return board.shipAt(coordinate);
	}

	public int currentPlayerHandSize()
	{
		return currentPlayer().handSize();
	}

	public Player currentPlayer()
	{
		return allPlayers.get(currentPlayerIndex);
	}

	public int maxLane()
	{
		return board.maxLane();
	}

	public int maxProgress()
	{
		return board.maxProgress();
	}

	public void placeEntity(Coordinate position, Entity entity)
	{
		board.placeEntity(position, entity);
	}

	public boolean currentPlayerIsInactive()
	{
		return winners.contains(currentPlayerIndex)
			|| forfeitedPlayers.contains(currentPlayerIndex);
	}

	public Coordinate coordinateOfPlayer(int playerId)
	{
		return board.findShip(playerId).e1();
	}

	public List<Player> allPlayers()
	{
		return allPlayers;
	}

	private void recordEndingTurnStats()
	{
		boardStatistics().collectPlaceAtEndOfTurn(currentTurnID(), board, winners.size());
		boardStatistics().setInactiveTurnIfTrue(currentTurnID());
		boardStatistics().setRiskLevelOfEndposition(currentTurnID(), this);
		boardStatistics().setEndPosition(currentTurnID(), currentPlayerPosition());
	}

}
