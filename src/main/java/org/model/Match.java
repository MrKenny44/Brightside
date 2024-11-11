package org.model;
import java.util.ArrayList;
import java.util.Arrays;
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

	private int currentPlayer = 0;
	private Board board = new Board();
	private List<Player> players
			= new ArrayList<>(Arrays.asList(new Player()));

	public Match()
	{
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