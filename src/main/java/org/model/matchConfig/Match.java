package org.model.matchConfig;
import com.google.gson.JsonParser;
import org.memento.IMemento;
import org.memento.MatchMemento;
import org.memento.Originator;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.moves.Move;
import org.model.cards.*;
import org.saveload.Memento;
import org.saveload.SlotSave;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>Match verwaltet die {@link Player} und das {@link Board}. In dem Zusammenhang ist Match dafür verantwortlich,
 * anzusagen, wann welcher Spieler dran ist und hält Schritt über die Runden-, und Zuganzahl.</p>
 *
 * <p>Die Klasse ist Teil des <strong>Memento Entwurfsmusters</strong>: Agiert als Urheber und ist somit dafür verantwortlich
 * neue {@link MatchMemento} Objekte zu erstellen und seinen Zustand an diese zu übergeben sowie den Zustand aus diesen
 * Objekten zu überschreiben. Dafür implementiert Match das {@link Originator} Interface.</p>
 */
public class Match implements Originator
{
	private int currentPlayer;
	private Board board;
	private List<Integer> activePlayers;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns = 0;
	private int numberRounds = 1;
	private Memento memento;
	//private SlotSave autoSaver;
	private boolean running;


    public Match(List<Card> cardSelection, List<Player> players, Board board, Player startingPlayer)
	{
		this.cardSelection = cardSelection;
		this.players = players;
		this.activePlayers = new ArrayList<>();
		for(Player p : players) {
			activePlayers.add(p.getPlayerID());
		}
		this.board = board;
		this.currentPlayer = startingPlayer.getPlayerID();
		this.running = true;
		this.memento = new Memento();
		memento.autoSave(this);
		//SlotSave autoSaver = new SlotSave();
		//autoSaver.save(SlotSave.SAVE_SLOT_AUTO, this);

	}

	public Board executeMove(Move move)
	{
		if(isRunning())
		{
			board = board.makeMove(move, currentPlayer);
			if(board.winners().contains(currentPlayer)){
				endTurn();
			}
			removeWinners();
		}
		return board;
	}

	public void endTurn()
	{
		if(isRunning())
		{
			findPlayerInActives(currentPlayer).getLoadout().drawCards(2);
			if(removeWinnerFromActivePlayers())
			{
				setCurrentPlayer(activePlayers.get((numberTurns) % activePlayers.size()));
			} else
			{
				setCurrentPlayer(activePlayers.get((numberTurns + 1) % activePlayers.size()));
				numberTurns++;
			}
			if(roundFinished())
			{
				endRound();
			}
			//SlotSave autoSaver = new SlotSave();
			//autoSaver.save(SlotSave.SAVE_SLOT_AUTO, this);
			memento.autoSave(this);
			if(activePlayers.size() <= 1)
			{
				setRunning(false);
			}
		}
	}

	public Player findPlayerInActives(int id) {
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
		if(activePlayers.size() == 1) {
			setRunning(false);
		}
	}

	private boolean removeWinnerFromActivePlayers()
	{
		if (board.winners().contains(currentPlayer))
		{
			activePlayers.remove(numberTurns);
			return true;
		}
		return false;
	}

	public Coordinate getCurrentPlayerPosition()
	{
		return board.findShip(currentPlayer).e1();
	}

	public int getCurrentPlayer()
	{
		return currentPlayer;
	}

	public Board getBoard()
	{
		return board;
	}

	public int getNumberTurns()
	{
		return numberTurns;
	}

	public int getNumberRounds()
	{
		return numberRounds;
	}

	public List<Player> getPlayers()
	{
		return players;
	}

	public List<Integer> getActivePlayers()
	{
		return activePlayers;
	}

	public void setCurrentPlayer(int currentPlayer)
	{
		this.currentPlayer = currentPlayer;
	}

	public void setBoard(Board board)
	{
		this.board = board;
	}

	public void setPlayers(List<Player> activePlayers)
	{
		this.players = activePlayers;
	}

	public void setActivePlayers(List<Integer> activePlayers)
	{
		this.activePlayers = activePlayers;
	}

	public List<Card> getCardSelection()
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

	private void setRunning(boolean running)
	{
		this.running = running;
	}

	public boolean isRunning()
	{
		return running;
	}

	/**
	 * Erstellt ein neues Memento Objekt und speichert seinen aktuellen Match Zustand in diesem.
	 * @return {@link MatchMemento} Objekt.
	 */
	@Override
	public IMemento stateInMemento() {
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
	public void stateFromMemento(IMemento memento) {
		MatchMemento matchMemento = (MatchMemento) memento;
		SlotSave slotSave = new SlotSave();
		Match matchState = slotSave.deserialize(JsonParser.parseString(matchMemento.getState()));
		this.setCurrentPlayer(matchState.getCurrentPlayer());
		this.setBoard(matchState.getBoard());
		this.setActivePlayers(new ArrayList<>(matchState.getActivePlayers()));
		this.setPlayers(new ArrayList<>(matchState.getPlayers()));
		this.setCardSelection(new ArrayList<>(matchState.getCardSelection()));
		this.setNumberTurns(matchState.getNumberTurns());
		this.setNumberRounds(matchState.getNumberRounds());
		this.setRunning(matchState.isRunning());
	}
}

