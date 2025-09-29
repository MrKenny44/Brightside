package org.model.entities;

import org.model.board.Collision;

public record Ship(int playerID) implements Entity
{
	@Override
	public boolean isShip()
	{
		return true;
	}

	@Override
	public boolean isShip(int playerID)
	{
		return playerID == this.playerID;
	}


	@Override
	public boolean isMine()
	{
		return false;
	}

	@Override
	public boolean isRock()
	{
		return false;
	}

	@Override
	public boolean isObstacle()
	{
		return false;
	}

	@Override
	public Collision landOn(Entity other)
	{
		return switch (other)
		{
			case Mine _ -> Collision.SHIP_LANDS_ON_MINE;
			case Rock _ -> Collision.SHIP_LANDS_ON_ROCK;
			case Ship _ -> Collision.SHIP_LANDS_ON_SHIP;
		};
	}

	@Override
	public boolean canBeManeuveredAround()
	{
		return true;
	}
}
