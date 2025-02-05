package org.model.board;

import org.model.moves.Move;

public class TranscribingBoard implements MoveResolver
{

	MoveResolver internalBoard;

	public TranscribingBoard(MoveResolver toDecorate)
	{
		this.internalBoard = toDecorate;
	}

	@Override
	public MoveResolver makeMove(Move move, int playerID)
	{
		return null;
	}

	@Override
	public MoveResult canMoveShip(int playerID, Direction[] movements)
	{
		return null;
	}

	@Override
	public MoveResolver moveShip(int playerID, Direction[] movements)
	{
		return null;
	}

	@Override
	public MoveResolver moveShip(int playerID, Direction direction)
	{
		return null;
	}

	@Override
	public MoveResult canSteerShip(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResolver steerShip(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResult canShoot(int id, Direction direction)
	{
		return null;
	}

	@Override
	public MoveResolver shoot(int id, Direction direction)
	{
		return null;
	}

	@Override
	public MoveResult canLayMine(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResult canLayMines(int id, Coordinate[] targets)
	{
		return null;
	}

	@Override
	public MoveResolver layMines(int id, Coordinate[] targets)
	{
		return null;
	}

	@Override
	public MoveResult canManeuverShip(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResolver maneuverShip(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResult canRam(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResolver ram(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResult canHook(int id, Coordinate target)
	{
		return null;
	}

	@Override
	public MoveResolver hook(int id, Coordinate target)
	{
		return null;
	}


}
