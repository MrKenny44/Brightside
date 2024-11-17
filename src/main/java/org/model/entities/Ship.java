package org.model.entities;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author
 */

public class Ship implements Entity
{
	final private int playerID;

	public Ship(int playerID)
	{
		this.playerID = playerID;
	}

	@Override
	public boolean isShip()
	{
		return true;
	}

	@Override
	public boolean isShip(int playerID) {
		return playerID == this.playerID;
	}

	@Override
	public boolean isRock()
	{
		return false;
	}
}
