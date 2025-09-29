package org.model.entities;

import org.model.board.Collision;

public record Mine(int playerID) implements Entity
{
	@Override
	public boolean isShip()
	{
		return false;
	}

	@Override
	public boolean isShip(int playerID)
	{
		return false;
	}

	@Override
	public boolean isMine()
	{
		return true;
	}

	@Override
	public boolean isRock()
	{
		return false;
	}

	@Override
	public boolean isObstacle()
	{
		return true;
	}

	@Override
	public Collision landOn(Entity other)
	{
		return switch(other)
		{
			case Mine _ -> Collision.MINE_LANDS_ON_MINE;
			case Rock _ -> Collision.MINE_LANDS_ON_ROCK;
			case Ship _ -> Collision.MINE_LANDS_ON_SHIP;
		};
	}

	@Override
	public boolean canBeManeuveredAround()
	{
		return true;
	}
}
