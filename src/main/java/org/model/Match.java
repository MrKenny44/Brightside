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
	private List<Player> activePlayers;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns;
	private int numberRounds;
	private Memento memento;
	private MatchState matchState;

	public Match(List<Card> cardSelection, List<Player> players, Board board, Player startingPlayer)
	{
		this.cardSelection = cardSelection;
		this.activePlayers = players;
		this.players = (List<Player>) ((ArrayList<Player>) activePlayers).clone();
		this.board = board;
		this.currentPlayer = startingPlayer;
		this.memento = new Memento();
		memento.saveState(this);
		numberTurns = 0;
		numberRounds = 1;
		matchState = MatchState.RUNNING;
	}

	public Board executeMove(Move move)
	{
		if(matchState.isRunning()) {
			board = board.makeMove(move, currentPlayer.getPlayerID());
			if(board.winners().contains(currentPlayer.getPlayerID())){
				endTurn();
			}
		}
		return board;
	}

	public void endTurn()
	{
		if(matchState.isRunning())
		{
			currentPlayer.getLoadout().drawCards(2);
			if(!removeWinnerFromActivePlayers())
			{
				setCurrentPlayer(activePlayers.get((numberTurns + 1) % activePlayers.size()));
				numberTurns++;
			} else
			{
				setCurrentPlayer(activePlayers.get((numberTurns) % activePlayers.size()));
			}
			if(roundFinished())
			{
				endRound();
			}
			memento.saveState(this);
			if(activePlayers.size() == 1)
			{
				setMatchState(MatchState.STOPPED);
			}
		}
	}

	private void endRound()
	{
		numberTurns = 0;
		board = board.driftMines();
		numberRounds++;
	}

	private boolean removeWinnerFromActivePlayers() {
		if (board.winners().contains(currentPlayer.getPlayerID())) {
			activePlayers.remove(currentPlayer);
			return true;
		}
		return false;
	}

	public Coordinate getCurrentPlayerPosition() {
		return board.findShip(currentPlayer.getPlayerID()).e1();
	}

	public Player getCurrentPlayer() {
		return currentPlayer;
	}

	public Board getBoard() {
		return board;
	}

	public int getNumberTurns() {
		return numberTurns;
	}

	public int getNumberRounds() {
		return numberRounds;
	}

	public List<Player> getPlayers() {
		return players;
	}

	public List<Player> getActivePlayers() {
		return activePlayers;
	}

	public Memento getMemento() {
		return memento;
	}

	public void setCurrentPlayer(Player currentPlayer) {
		this.currentPlayer = currentPlayer;
	}

	public void setBoard(Board board) {
		this.board = board;
	}

	public void setPlayers(List<Player> activePlayers) {
		this.players = activePlayers;
	}

	public void setActivePlayers(List<Player> activePlayers) {
		this.activePlayers = activePlayers;
	}

	public List<Card> getCardSelection() {
		return cardSelection;
	}

	public void setCardSelection(List<Card> cardSelection) {
		this.cardSelection = cardSelection;
	}

	public void setNumberTurns(int numberTurns) {
		this.numberTurns = numberTurns;
	}

	public void setNumberRounds(int numberRounds) {
		this.numberRounds = numberRounds;
	}

	private boolean roundFinished() {
		return numberTurns == activePlayers.size();
	}

	private void setMatchState(MatchState matchState) {
		this.matchState = matchState;
	}

	public MatchState getMatchState() {
		return matchState;
	}

}

