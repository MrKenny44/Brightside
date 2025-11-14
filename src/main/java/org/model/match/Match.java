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
	private int currentTurn;
	private Board board;
	private List<Integer> activePlayers;
	private List<Integer> winners;
	private List<Player> players;
	private List<Card> startingLoadout;
	private int numberTurns;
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
		this.players = players;
		this.activePlayers = new ArrayList<>();
		this.winners = new ArrayList<>();
		for(Player p : players)
		{
			activePlayers.add(p.getPlayerID());
		}

		this.board = new TranscribingBoard(board);


		this.currentTurn = startingPlayer.getPlayerID();
		numberTurns = activePlayers.indexOf(currentTurn);
	}


	public void executeCheatMove(Card card, Move move)
	{
		if(!isOver())
		{
			var boardAndWinners = board.makeMove(move, currentTurn);
			board = boardAndWinners.e1();
			winners.addAll(boardAndWinners.e2());
			currentPlayer().discardFromHand(card);
			boardStatistics().ifPresent(stats
				-> stats.incrementMovePlayed(move, currentTurn));
			if(currentPlayerHasWon())
			{
				endTurn();
			}
			removeWinners();
		}
	}

	public void endTurn()
	{
		if(!isOver())
		{
			activePlayerByID(currentTurn).loadout().drawCards(2);
			boardStatistics().ifPresent(
				stats -> stats.collectPlaceAtEndOfTurn(currentTurn, board()));
			boardStatistics().ifPresent(stats
				-> stats.incrementTurnsPlayed(currentTurn()));
			if(removeWinnerCurrentPlayer())
			{
				setCurrentTurn(activePlayers.get((numberTurns) % activePlayers.size()));
			}
			else
			{
				setCurrentTurn(activePlayers.get((numberTurns + 1) % activePlayers.size()));
				numberTurns++;
			}

			if(roundFinished())
			{
				endRound();
			}
		}
	}

	public void forfeit(int playerID)
	{
		board.removeShip(playerID);
	}

	public Player activePlayerByID(int id)
	{
		for(Player player : players)
		{
			if(player.getPlayerID() == id)
			{
				return player;
			}
		}
		return null;
	}

	private void endRound()
	{
		numberTurns = 0;
		board = board.driftMines();
		numberRounds++;
		boardStatistics().ifPresent(stats -> stats.setRoundsPlayed(numberRounds));
	}

	private void removeWinners()
	{
		for(int player : board.winners())
		{
			if(activePlayers.contains(player))
			{
				activePlayers.remove(Integer.valueOf(player));
			}
		}
	}

	private boolean removeWinnerCurrentPlayer()
	{
		if (board.winners().contains(currentTurn))
		{
			activePlayers.remove(numberTurns);
			return true;
		}
		return false;
	}

	public Coordinate currentPlayerPosition()
	{
		return board.findShip(currentTurn).e1();
	}

	public int currentTurn()
	{
		return currentTurn;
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

	public int numberTurns()
	{
		return numberTurns;
	}

	public int numberRounds()
	{
		return numberRounds;
	}

	public List<Player> players()
	{
		return players;
	}

	public List<Integer> activePlayers()
	{
		return activePlayers;
	}

	public List<Integer> winners()
	{
		return this.winners;
	}

	public List<Card> startingLoadout()
	{
		return startingLoadout;
	}

	private boolean roundFinished()
	{
		return numberTurns == activePlayers.size();
	}

	public boolean isOver()
	{
		return activePlayers.size() <= 1;
	}

	public Optional<BoardStatistics> boardStatistics()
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
	public void stateFromMemento(Memento memento)
	{
		MatchMemento matchMemento = (MatchMemento) memento;
		var deSerializer = new DeSerializer();
		Match matchState
			= deSerializer
				.deserialize(JsonParser.parseString(matchMemento.getState()), Match.class);
		this.setCurrentTurn(matchState.currentTurn());
		this.setBoard(matchState.board());
		this.setPlayers(new ArrayList<>(matchState.players()));
		this.setActivePlayers(new ArrayList<>(matchState.activePlayers()));
		this.setStartingLoadout(new ArrayList<>(matchState.startingLoadout()));
		this.setNumberTurns(matchState.numberTurns());
		this.setNumberRounds(matchState.numberRounds());
		this.board.setBoardStatistics(matchState.boardStatistics().orElse(null));
	}

	private void setCurrentTurn(int currentTurn)
	{
		this.currentTurn = currentTurn;
	}

	private void setBoard(Board board)
	{
		this.board = board;
	}

	private void setPlayers(List<Player> players)
	{
		this.players = players;
	}

	private void setActivePlayers(List<Integer> activePlayers)
	{
		this.activePlayers = activePlayers;
	}

	private void setStartingLoadout(List<Card> startingLoadout)
	{
		this.startingLoadout = startingLoadout;
	}

	private void setNumberTurns(int numberTurns)
	{
		this.numberTurns = numberTurns;
	}

	private void setNumberRounds(int numberRounds)
	{
		this.numberRounds = numberRounds;
	}

	public void currentPlayerPlayCard(Card playedCard, Coordinate[] targets)
	{
		if(!currentPlayer().isHolding(playedCard))
		{
			return;
		}

		var move = moveFactory.produceMove(playedCard, targets);

		if(board.canMakeMove(move, currentTurn).isValid())
		{
			var boardAndWinners = board.makeMove(move, currentTurn);
			board = boardAndWinners.e1();
			winners.addAll(boardAndWinners.e2());
			currentPlayer().discardFromHand(playedCard);
			numberMoves++;
			boardStatistics().ifPresent(stats -> stats.incrementMovePlayed(move, currentTurn));

			if(!currentPlayerHasWon())
			{
				removeWinners();
			}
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
		return activePlayerByID(currentTurn);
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

	public boolean currentPlayerHasWon()
	{
		return board.winners().contains(currentPlayer().getPlayerID());
	}

	public Coordinate coordinateOfPlayer(int playerId)
	{
		return board.findShip(playerId).e1();
	}
}
