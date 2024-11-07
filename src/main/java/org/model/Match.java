package org.model;
import java.util.ArrayList;
import java.util.Arrays;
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

	final private int currentPlayer = 0;
	final private Board board = new Board();
	final private List<Player> players
			= new ArrayList<>(Arrays.asList(new Player()));

	public Match()
	{
	}

	public Match afterPlaying(int cardNumberOnHand)
	{
		return this;
	}

}