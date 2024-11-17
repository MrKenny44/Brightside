package org.model.entities;
/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public interface Entity
{
	public boolean isShip();

	public boolean isRock();

	public boolean isShip(int playerID);
}
