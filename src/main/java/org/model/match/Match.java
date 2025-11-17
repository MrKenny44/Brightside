package org.model.match;

import com.google.gson.JsonParser;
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

	private int currentPlayerIndex;
	private List<Player> activePlayers;
	private List<Player> winners;

	// There is currently no guarantee that the player in the starting order
	// and the corresponding player in activePlayers or winners are == .
	// De-/Serialization currently breaks that link.
	private List<Player> startingPlayerOrder;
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
		this.activePlayers = new ArrayList<>(players);
		this.winners = new ArrayList<>(players.size());

		startingPlayerOrder = new ArrayList<>(players);

		this.board = new TranscribingBoard(board);

		currentPlayerIndex = 0;

		for(int i=0; i<activePlayers.size(); i++)
		{
			if(activePlayers.get(i) == startingPlayer)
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
			var winnersOfThisTurn = boardAndWinners.e2();
			moveFromActiveToWinners(winnersOfThisTurn);

			currentPlayer().discardFromHand(card);

			boardStatistics().incrementMovePlayed(move, currentTurnID());

			endTurnIfAlreadyWon();
		}
	}

	private int currentTurnID()
	{
		return activePlayers.get(currentPlayerIndex).getPlayerID();
	}

	private void moveFromActiveToWinners(List<Integer> playerIDs)
	{
		var playersToRemove = activePlayers.stream()
			.filter(player -> playerIDs.contains(player.getPlayerID()))
			.toList();

		activePlayers.removeAll(playersToRemove);
		winners.addAll(playersToRemove);
	}

	public void endTurn()
	{
		if(!isOver())
		{
			currentPlayer().loadout().drawCards(2);
			boardStatistics().collectPlaceAtEndOfTurn(currentTurnID(), board, winners.size());
			boardStatistics().incrementTurnsPlayed(currentTurnID());

			currentPlayerIndex++;

			if(currentPlayerIndex == activePlayers.size())
			{
				currentPlayerIndex = 0;
				board = board.driftMines();

				numberRounds++;
				boardStatistics().setRoundsPlayed(numberRounds);
			}
		}
	}

	public void forfeit(int playerID)
	{
		moveFromActiveToWinners(List.of(playerID));
		board.removeShip(playerID);
	}

	public Player activePlayerByID(int id)
	{
		return activePlayers.stream()
			.filter(player -> player.getPlayerID() == id)
			.findFirst()
			.orElse(null);
	}

	public Coordinate currentPlayerPosition()
	{
		return board.findShip(currentTurnID()).e1();
	}

	public int currentTurn()
	{
		return currentTurnID();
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
		for(int i = 0; i< startingPlayerOrder.size(); i++)
		{
			if(startingPlayerOrder.get(i).getPlayerID() == playerID)
			{
				return i;
			}
		}

		return 0;
	}

	public int positionInStartingOrder(Player player)
	{
		// .indexOf() won't work here, the player we're looking for might not be ==
		// They might just have the same ID.
		return startingPlayerOrder.stream()
			.map(Player::getPlayerID)
			.filter(idInStartingOrder -> idInStartingOrder == player.getPlayerID())
			.findFirst()
			.orElse(0);
	}

	public List<Player> startingPlayerOrder()
	{
		return startingPlayerOrder;
	}

	public int totalPlayerCount()
	{
		return activePlayers.size() + winners.size();
	}

	public List<Integer> activePlayerIDs()
	{
		return activePlayers.stream().map(Player::getPlayerID).toList();
	}

	public List<Player> winners()
	{
		return this.winners;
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
		String matchJson = deSerializer.serialize(this);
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
		Match matchState
			= deSerializer
				.deserialize(JsonParser.parseString(matchMemento.getState()), Match.class);
		this.setCurrentPlayerIndex(matchState.currentPlayerIndex);
		this.setBoard(matchState.board);
		this.setStartingPlayerOrder(new ArrayList<>(matchState.startingPlayerOrder));
		this.setActivePlayers(new ArrayList<>(matchState.activePlayers));
		this.setWinners(new ArrayList<>(matchState.winners));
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

	private void setStartingPlayerOrder(List<Player> startingPlayerOrder)
	{
		this.startingPlayerOrder = startingPlayerOrder;
	}

	private void setActivePlayers(List<Player> activePlayers)
	{
		this.activePlayers = activePlayers;
	}

	private void setWinners(List<Player> winners)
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
			moveFromActiveToWinners(boardAndWinners.e2());
			currentPlayer().discardFromHand(playedCard);
			numberMoves++;
			boardStatistics().incrementMovePlayed(move, currentTurnID());

			endTurnIfAlreadyWon();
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
			return ((ComputerPlayer) currentPlayer()).getOptimalMoves(this);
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

	private Player currentPlayer()
	{
		return activePlayers.get(currentPlayerIndex);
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

	public void endTurnIfAlreadyWon()
	{
		if(currentPlayerHasWon())
		{
			endTurn();
		}
	}

	public boolean currentPlayerHasWon()
	{
		return winners.contains(currentPlayer());
	}

	public Coordinate coordinateOfPlayer(int playerId)
	{
		return board.findShip(playerId).e1();
	}
}
