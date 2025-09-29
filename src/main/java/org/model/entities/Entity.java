package org.model.entities;

import org.model.board.Collision;

public sealed interface Entity
	permits
		Mine,
		Rock,
		Ship
{

	boolean isShip();

	boolean isRock();

	boolean isShip(int playerID);

	boolean isMine();

	boolean isObstacle();

	Collision landOn(Entity other);

	boolean canBeManeuveredAround();
}
