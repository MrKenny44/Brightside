package org.model;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.cards.*;
import org.saveload.Memento;

import java.util.ArrayList;
import java.util.List;

public class Match
{
	private Player currentPlayer;
	private Board board;
	private List<Integer> activePlayers;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns = 0;
	private int numberRounds = 1;
	private Memento memento;
	private boolean running;

    public Match() {

    }

    public Match(List<Card> cardSelection, List<Player> players, Board board, Player startingPlayer, String mementoSaveSlot)
	{
		this.cardSelection = cardSelection;
		this.players = players;
		this.activePlayers = new ArrayList<Integer>();
		for(Player p : players) {
			activePlayers.add(p.getPlayerID());
		}
		this.board = board;
		this.currentPlayer = startingPlayer;
		this.running = true;
		this.memento = new Memento(mementoSaveSlot);
		memento.saveState(this);
	}

	public Board executeMove(Move move)
	{
		if(isRunning())
		{
			board = board.makeMove(move, currentPlayer.getPlayerID());
			if(board.winners().contains(currentPlayer.getPlayerID())){
				endTurn();
			}
		}
		return board;
	}

	public void endTurn()
	{
		System.out.println(numberTurns);
		if(isRunning())
		{
			currentPlayer.getLoadout().drawCards(2);
			if(removeWinnerFromActivePlayers())
			{
				setCurrentPlayer(findPlayerInActives(activePlayers.get((numberTurns) % activePlayers.size())));
			} else
			{
				setCurrentPlayer(findPlayerInActives(activePlayers.get((numberTurns + 1) % activePlayers.size())));
				numberTurns++;
			}
			if(roundFinished())
			{
				endRound();
			}
			memento.saveState(this);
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

	private boolean removeWinnerFromActivePlayers() {
		if (board.winners().contains(currentPlayer.getPlayerID()))
		{
			activePlayers.remove(numberTurns);
			return true;
		}
		return false;
	}

	public Coordinate getCurrentPlayerPosition()
	{
		return board.findShip(currentPlayer.getPlayerID()).e1();
	}

	public Player getCurrentPlayer()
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

	public Memento getMemento()
	{
		return memento;
	}

	public void setCurrentPlayer(Player currentPlayer)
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

}

