package org.model.entities;

import org.model.Collision;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public interface Entity
{

	String rock = "rock";
	String ship = "ship";
	String mine = "mine";

	public String identifier();

	public boolean isShip();

	public boolean isRock();

	public boolean isShip(int playerID);

	public boolean isMine();

	public boolean isObstacle();

	public Collision landOn(Entity other);
}
