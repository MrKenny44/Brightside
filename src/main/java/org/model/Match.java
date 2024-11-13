package org.model;
import org.model.cards.Card;
import org.model.entities.Entity;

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

	private int currentPlayer;
	private Board board;
	private List<Player> players;
	private List<Card> cardSelection;

	public Match(MatchBuilder matchBuilder)
	{
		this.currentPlayer = matchBuilder.currentPlayer;
		this.board = matchBuilder.board;
		this.cardSelection = matchBuilder.cardSelection;
		this.players = matchBuilder.players;
	}

	public HashMap<Coordinate, Entity> boardLayout()
	{
		return board.boardLayout();
	}

	public Match afterPlaying(int cardNumberOnHand)
	{
		return this;
	}

}