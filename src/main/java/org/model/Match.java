package org.model;
import org.model.moves.Move;
import org.model.cards.*;
import org.saveload.Memento;

import java.util.List;

public class Match
{

	private Player currentPlayer;
	private Board board;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns;
	private int numberRounds;
	private final Memento memento;
	private MatchState matchState;

	public Match(List<Card> cardSelection, List<Player> players, Board board, Player startingPlayer)
	{
		this.cardSelection = cardSelection;
		this.players = players;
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
		board = board.makeMove(move, currentPlayer.getPlayerID());
		if(isGameOver()) {
			setMatchState(MatchState.GAME_OVER);
		}
		return board;
	}

	public void endTurn()
	{
		currentPlayer.getLoadout().drawCards(2);
		setCurrentPlayer(players.get((numberTurns + 1) % players.size()));
		numberTurns++;
		if(roundFinished())
		{
			endRound();
		}
		memento.saveState(this);
	}

	private void endRound()
	{
		numberTurns = 0;
		board = board.driftMines();
		numberRounds++;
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

	public Memento getMemento() {
		return memento;
	}

	public void setCurrentPlayer(Player currentPlayer) {
		this.currentPlayer = currentPlayer;
	}

	public void setBoard(Board board) {
		this.board = board;
	}

	public void setPlayers(List<Player> players) {
		this.players = players;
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
		return numberTurns == players.size();
	}

	public boolean isGameOver() {
		return getCurrentPlayerPosition().lane() == board.maxLane;
	}

	public void setMatchState(MatchState matchState) {
		this.matchState = matchState;
	}

	public MatchState getMatchState() {
		return matchState;
	}

}

