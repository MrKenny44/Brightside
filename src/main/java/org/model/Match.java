package org.model;
import org.model.entities.Entity;
import org.model.moves.Move;
import org.model.cards.*;
import java.util.HashMap;
import java.util.List;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author
 */

public class Match
{

	private Player currentPlayer;
	private Board board;
	private List<Player> players;
	private List<Card> cardSelection;
	private int numberTurns;
	private int numberRounds;

	public Match(Setup setup)
	{
		this.cardSelection = setup.cardSelection;
		this.players = setup.players;
		this.board = setup.board;
		this.currentPlayer = setup.currentPlayer;
		numberTurns = 0;
		numberRounds = 1;
	}

	public Board executeMove(Move move)
	{
		board = board.makeMove(move, currentPlayer.getPlayerID());
		return board;
	}

	public Board endTurn()
	{
		currentPlayer = players.get((currentPlayer.getPlayerID()+ 1) % players.size());
		currentPlayer.getLoadout().drawCards(2);
		numberTurns++;
		if(numberTurns == players.size()) {
			numberTurns = 0;
			return endRound();
		}
		return board;
	}

	private Board endRound()
	{
		board = board.driftMines();
		numberRounds++;
		return board;
	}

	public HashMap<Coordinate, Entity> boardLayout()
	{
		return board.boardLayout();
	}

	public Match afterPlaying(int cardNumberOnHand)
	{
		return this;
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

}