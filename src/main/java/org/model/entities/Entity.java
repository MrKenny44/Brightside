package org.model.entities;

import org.model.Collision;

public interface Entity
{
	public boolean isShip();

	public boolean isRock();

	public boolean isShip(int playerID);

	public boolean isMine();

	public boolean isObstacle();

	public Collision landOn(Entity other);

	public boolean canBeManeuveredAround();
}
