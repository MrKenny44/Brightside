package org.model.moves;

import org.model.board.Coordinate;
import org.model.board.GameBoard;
import org.model.board.Direction;
import org.model.board.MoveResult;

import java.util.Arrays;
import java.util.stream.Collectors;

public non-sealed class ForwardMove implements Move
{

	Direction[] directions;

	public ForwardMove(int howMany)
	{
		directions = new Direction[howMany];
		Arrays.fill(directions, Direction.FORWARD);
	}

	@Override
	public GameBoard playOn(GameBoard board, int playerID)
	{
		return board.moveShip(playerID, directions);
	}

	@Override
	public MoveResult canPlayOn(GameBoard board, int playerID)
	{
		return board.canMoveShip(playerID, directions);
	}

	@Override
	public String transcribe()
	{
		return Arrays.stream(directions)
				.map(Direction::transcribe)
				.collect(Collectors.joining(",","Bewegen nach [","]"));
	}

	public Direction[] getDirections()
	{
		return directions;
	}

	public Coordinate[] getTargets(Coordinate start)
	{
		Coordinate[] targets = new Coordinate[directions.length];
		Coordinate current = start;
		for (int i = 0; i < directions.length; i++)
		{
			current = directions[i].appliedTo(current);
			targets[i] = current;
		}
		return targets;
	}

}
