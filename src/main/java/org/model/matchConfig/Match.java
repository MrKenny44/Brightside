package org.model.matchConfig;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.cards.*;
import org.saveload.Memento;

import java.util.ArrayList;
import java.util.List;

public class Match
{
	private int currentPlayer;
	private Board board;
	private List<Integer> activePlayers;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns = 0;
	private int numberRounds = 1;
	private Memento memento;
	private boolean running;


    public Match(List<Card> cardSelection, List<Player> players, Board board, Player startingPlayer)
	{
		this.cardSelection = cardSelection;
		this.players = players;
		this.activePlayers = new ArrayList<Integer>();
		for(Player p : players) {
			activePlayers.add(p.getPlayerID());
		}
		this.board = board;
		this.currentPlayer = startingPlayer.getPlayerID();
		this.running = true;
		this.memento = new Memento();
		memento.saveState(this);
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

	public Memento getMemento()
	{
		return memento;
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

}

