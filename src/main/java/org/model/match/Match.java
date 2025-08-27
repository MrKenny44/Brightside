package org.model.match;

import com.google.gson.JsonParser;
import org.memento.IMemento;
import org.memento.MatchMemento;
import org.memento.MementoOriginator;
import org.model.board.*;
import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.Move;
import org.model.cards.*;
import org.model.moves.MoveFactory;
import org.saveload.AutoSaving;
import org.saveload.SlotSave;
import org.model.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * <p>Match verwaltet die {@link Player} und das {@link GameBoard}. In dem Zusammenhang ist Match
 * dafür verantwortlich, anzusagen, wann welcher Spieler dran ist und hält Schritt über
 * die Runden-/, und Zuganzahl.</p>
 *
 * <p>Die Klasse ist Teil des <strong>Memento Entwurfsmusters</strong>: Agiert als Urheber und ist
 * somit dafür verantwortlich, neue {@link MatchMemento} Objekte zu erstellen und seinen Zustand
 * an diese zu übergeben sowie den Zustand aus diesen Objekten zu überschreiben.
 * Dafür implementiert Match das {@link MementoOriginator} Interface.</p>
 */
public class Match implements MementoOriginator
{
	private int currentTurn;
	private Board board;
	private List<Integer> activePlayers;
	private List<Player> players;
	// The starting loadout is recorded here to check against when validating a match
	private List<Card> startingLoadout;
	private int numberTurns;
	private int numberRounds = 1;
	private volatile boolean isOver;
	private final MoveFactory moveFactory = new MoveFactory();

	public Match(List<Card> startingLoadout, List<Player> players,
				 Board board, Player startingPlayer)
	{
		this.startingLoadout = startingLoadout;
		this.players = players;
		this.activePlayers = new ArrayList<>();
		for(Player p : players)
		{
			activePlayers.add(p.getPlayerID());
		}

		TranscribingBoard transcribingBoard = new TranscribingBoard(board);
		this.board = transcribingBoard;

		BoardStatistics boardStatistics = new BoardStatistics(players);
		this.board.setBoardStatistics(boardStatistics);

		this.currentTurn = startingPlayer.getPlayerID();
		numberTurns = activePlayers.indexOf(currentTurn);

		this.isOver = false;
		AutoSaving.autoSave(this);
	}


	void executeCheatMove(Card card, Move move)
	{
		if(!isOver())
		{
			board = board.makeMove(move, currentTurn);
			currentPlayer().discardFromHand(card);
			boardStatistics().ifPresent((stats) -> stats.incrementMovePlayed(move, currentTurn));
			if(board.winners().contains(currentTurn))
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
				(stats) -> stats.collectPlaceAtEndOfTurn(currentTurn, board()));
			boardStatistics().ifPresent((stats) -> stats.incrementTurnsPlayed(currentTurn()));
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
			if(activePlayers.size() <= 1)
			{
				setOver(true);
			}
			else
			{
                AutoSaving.autoSave(this);
			}
		}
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
		boardStatistics().ifPresent((stats) -> stats.setRoundsPlayed(numberRounds));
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

		if(activePlayers.size() == 1)
		{
			setOver(true);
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

	public void setCurrentTurn(int currentTurn)
	{
		this.currentTurn = currentTurn;
	}

	public void setBoard(Board board)
	{
		this.board = board;
	}

	public void setPlayers(List<Player> players)
	{
		this.players = players;
	}

	public void setActivePlayers(List<Integer> activePlayers)
	{
		this.activePlayers = activePlayers;
	}

	public List<Card> startingLoadout()
	{
		return startingLoadout;
	}

	public void setStartingLoadout(List<Card> startingLoadout)
	{
		this.startingLoadout = startingLoadout;
	}

	public void setNumberTurns(int numberTurns)
	{
		this.numberTurns = numberTurns;
	}

	public void setNumberRounds(int numberRounds)
	{
		this.numberRounds = numberRounds;
	}

	private boolean roundFinished()
	{
		return numberTurns == activePlayers.size();
	}

	public void setOver(boolean isOver)
	{
		this.isOver = isOver;
	}

	public boolean isOver()
	{
		return isOver;
	}

	public int test()
	{
		return 0;
	}

	public Optional<BoardStatistics> boardStatistics()
	{
		return board.boardStatistics();
	}

	/**
	 * Erstellt ein neues Memento Objekt und speichert seinen aktuellen Match Zustand in diesem.
	 * @return {@link MatchMemento} Objekt.
	 */
	@Override
	public IMemento stateInMemento()
	{
		SlotSave slotSave = new SlotSave();
		String matchJson = slotSave.serialize(this);
		MatchMemento memento = new MatchMemento();
		memento.setState(matchJson);
		return memento;
	}

	/**
	 * Stellt einen früheren Zustand aus einem Memento Objekt wieder her.
	 * @param memento Früherer Match Zustand.
	 */
	@Override
	public void stateFromMemento(IMemento memento)
	{
		MatchMemento matchMemento = (MatchMemento) memento;
		SlotSave slotSave = new SlotSave();
		Match matchState = slotSave.deserialize(JsonParser.parseString(matchMemento.getState()));
		this.setCurrentTurn(matchState.currentTurn());
		this.setBoard(matchState.board());
		this.setPlayers(new ArrayList<>(matchState.players()));
		this.setActivePlayers(new ArrayList<>(matchState.activePlayers()));
		this.setStartingLoadout(new ArrayList<>(matchState.startingLoadout()));
		this.setNumberTurns(matchState.numberTurns());
		this.setNumberRounds(matchState.numberRounds());
		this.setOver(false);
		this.board.setBoardStatistics(matchState.boardStatistics().orElse(null));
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
			board = board.makeMove(move, currentTurn);
			currentPlayer().discardFromHand(playedCard);
			boardStatistics().ifPresent((stats) -> stats.incrementMovePlayed(move, currentTurn));
			if(!currentPlayerHasWon())
			{
				removeWinners();
			}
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
}
