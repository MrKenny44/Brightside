package org.model.match;

import com.google.gson.JsonParser;
import org.memento.IMemento;
import org.memento.MatchMemento;
import org.memento.MementoOriginator;
import org.model.board.*;
import org.model.board.stats.BoardStatistics;
import org.model.moves.Move;
import org.model.cards.*;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.saveload.AutoSaving;
import org.saveload.SlotSave;
import org.model.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>Match verwaltet die {@link Player} und das {@link Board}. In dem Zusammenhang ist Match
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
	private int currentPlayer;
	private MoveResolver board;
	private List<Integer> activePlayers;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns;
	private int numberRounds = 1;
	private boolean running;
	private LiveTranscript liveTranscript;
	//private BoardStatistics boardStatistics;

    public Match(List<Card> cardSelection, List<Player> players,
				 MoveResolver board, Player startingPlayer)
	{
		this.cardSelection = cardSelection;
		this.players = players;
		//this.boardStatistics = new BoardStatistics(players);
		BoardStatistics boardStatistics = new BoardStatistics(players);

		this.activePlayers = new ArrayList<>();
		for(Player p : players)
		{
			activePlayers.add(p.getPlayerID());
		}

		TranscribingBoard transcribingBoard = new TranscribingBoard(board);
		this.liveTranscript = transcribingBoard.getTranscript();
		this.board = transcribingBoard;
		this.board.setBoardStatistics(boardStatistics);

		this.currentPlayer = startingPlayer.getPlayerID();
		numberTurns = activePlayers.indexOf(currentPlayer);

		this.running = true;
		AutoSaving.autoSave(this);
	}

	public boolean executeMove(Move move)
	{
		boolean winning = false;
		if(isRunning())
		{
			board = board.makeMove(move, currentPlayer);
			board.boardStatistics().incrementMovePlayed(move, currentPlayer);
			if(board.winners().contains(currentPlayer))
			{
				winning = true;
				endTurn();
			}
			removeWinners();
		}
		return winning;
	}

	public void endTurn()
	{
		if(isRunning())
		{
			findPlayerInActives(currentPlayer).loadout().drawCards(2);
			board.boardStatistics().incrementTurnsPlayed(currentPlayer);
			if(removeWinnerCurrentPlayer())
			{
				setCurrentPlayer(activePlayers.get((numberTurns) % activePlayers.size()));
			}
			else
			{
				setCurrentPlayer(activePlayers.get((numberTurns + 1) % activePlayers.size()));
				numberTurns++;
			}
			if(roundFinished())
			{
				endRound();
			}

			if(activePlayers.size() <= 1)
			{
				setRunning(false);
			}
			else
			{
                AutoSaving.autoSave(this);
			}
		}
	}

	public Player findPlayerInActives(int id)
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
		board.boardStatistics().setRoundsPlayed(numberRounds);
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
			setRunning(false);
		}
	}

	private boolean removeWinnerCurrentPlayer()
	{
		if (board.winners().contains(currentPlayer))
		{
			activePlayers.remove(numberTurns);
			return true;
		}
		return false;
	}

	public Coordinate currentPlayerPosition()
	{
		return board.findShip(currentPlayer).e1();
	}

	public int currentPlayer()
	{
		return currentPlayer;
	}

	public MoveResolver board()
	{
		return board;
	}

	public String getTranscript()
	{
		if(liveTranscript == null)
		{
			throw new IllegalStateException("Transcript has not been initialized");
		}
		return liveTranscript.toString();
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

	public Player findPlayerByID(int id)
	{
		for (Player player : players)
		{
			if (player.getPlayerID() == id)
			{
				return player;
			}
		}
		return null;
	}

	public List<Integer> activePlayers()
	{
		return activePlayers;
	}

	public void setCurrentPlayer(int currentPlayer)
	{
		this.currentPlayer = currentPlayer;
	}

	public void setBoard(MoveResolver board)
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

	public List<Card> cardSelection()
	{
		return cardSelection;
	}

	public void setCardSelection(List<Card> cardSelection)
	{
		this.cardSelection = cardSelection;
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

	public void setRunning(boolean running)
	{
		this.running = running;
	}

	public boolean isRunning()
	{
		return running;
	}

	public BoardStatistics boardStatistics()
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
		this.setCurrentPlayer(matchState.currentPlayer());
		this.setBoard(matchState.board());
		this.setPlayers(new ArrayList<>(matchState.players()));
		this.setActivePlayers(new ArrayList<>(matchState.activePlayers()));
		this.setCardSelection(new ArrayList<>(matchState.cardSelection()));
		this.setNumberTurns(matchState.numberTurns());
		this.setNumberRounds(matchState.numberRounds());
		this.setRunning(true);
		//this.setBoardStatistics(matchState.boardStatistics());
		this.board.setBoardStatistics(matchState.board().boardStatistics());
	}



}
