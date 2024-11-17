package org.model.entities;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public class Mine implements Entity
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
	public boolean isRock()
	{
		return false;
	}
}
