package org.model;

import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.Move;
import org.util.T2;

import java.util.*;

public class Board
{

	final int length;
	final int width;

	final HashMap<Coordinate, Entity> boardLayout = new HashMap<>();

	public Board(int length, int width)
	{
		this.length = length;
		this.width = width;
	}

	Board()
	{
		this(10, 5);
	}

	public int width()
	{
		return width;
	}

	public int length()
	{
		return length;
	}

	public HashMap<Coordinate, Entity> boardLayout()
	{
		return this.boardLayout;
	}

	public boolean isEmpty()
	{
		return boardLayout.isEmpty();
	}

	public Board prepared()
	{
		return this.placeEntity(new Coordinate(2,1), new Ship(0))
				.placeEntity(new Coordinate(3,1), new Ship(1))
				.placeEntity(new Coordinate(4,1), new Ship(2));
	}

	public Board makeMove(Move move, int playerID)
	{
		return move.playOn(this, playerID);
	}

	private MoveResult canMoveShip(int playerID, Direction direction)
	{
		Coordinate currentPosition = findShip(playerID).e1();
		Coordinate targetPosition = direction.appliedTo(currentPosition);

		if(shipAt(targetPosition).isPresent())
			{ return MoveResult.SPACE_IS_OCCUPIED; }
		else if(!positionIsInBounds(targetPosition))
			{ return MoveResult.OUT_OF_BOUNDS; }
		else
			{ return MoveResult.VALID; }
	}

	public MoveResult canMoveShip(int playerID, Direction[] movements)
	{
		return canMoveShip(playerID, movements[0]);
	}

	public Board moveShip(int playerID, Direction[] movements)
	{
		var origin_ship = findShip(playerID);
		var origin = origin_ship.e1();
		var movedShip = origin_ship.e2();

		var result = this;

		for (Direction direction:movements)
		{
			var target = direction.appliedTo(origin);

			if(!isValidPositionForShip(target))
				{ return result; }
			else if(obstacleAt(target).isPresent())
			{
				return result
					.clear(origin)
					.placeEntity(target, movedShip);
			}
			else
			{
				result = result
					.clear(origin)
					.placeEntity(target, movedShip);

				origin = direction.appliedTo(origin);
			}

		}
		return result;
	}

	public Board moveShip(int playerID, Direction direction)
	{
		var origin_ship = findShip(playerID);
		var origin = origin_ship.e1();
		var movedShip = origin_ship.e2();
		var target = direction.appliedTo(origin);

		var failure = this;

		if(!isValidPositionForShip(target))
			{ return failure; }
		else
		{
			return this
				.clear(origin)
				.placeEntity(target, movedShip);
		}
	}

	public MoveResult canSteerShip(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public Board steerShip(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public MoveResult canShoot(int id, Direction direction)
	{
		return MoveResult.VALID;
	}

	public Board shoot(int id, Direction direction)
	{
		throw new RuntimeException("Under construction.");
	}

	public MoveResult canLayMine(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public Board layMines(int id, Coordinate[] targets)
	{
		throw new RuntimeException("Under construction.");
	}

	public MoveResult canManeuverShip(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public Board maneuverShip(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public MoveResult canRam(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public Board ram(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public MoveResult canHook(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	public Board hook(int id, Coordinate target)
	{
		throw new RuntimeException("Under construction.");
	}

	private boolean isValidPositionForShip(Coordinate target)
	{
		return shipAt(target).isEmpty()&& positionIsInBounds(target);
	}

	Board placeEntity(Coordinate position, Entity placedEntity)
	{
		if(!positionIsInBounds(position))
			{ return this; }

		if(at(position).isEmpty())
		{
			boardLayout.put(position, placedEntity);
			return this;
		}

		var preexistingEntity = at(position).get();

		var collision = placedEntity.landOn(preexistingEntity);

		switch(collision)
		{
			case ROCK_LANDS_ON_ANYTHING ->
				{ throw new RuntimeException("Cannot put Rock on non-empty space. This case needs checking."); }

			case SHIP_LANDS_ON_SHIP ->
				{ throw new RuntimeException("Cannot put ship on other ship. This case needs checking."); }

			case MINE_LANDS_ON_MINE ->
				{ boardLayout.remove(position); }

			case MINE_LANDS_ON_ROCK ->
			{
				boardLayout.remove(position);
				//spawnRock();
			}

			case MINE_LANDS_ON_SHIP ->
				{ setBack((Ship) placedEntity, position); }

			case SHIP_LANDS_ON_MINE ->
			{
				boardLayout.remove(position);
				setBack((Ship) placedEntity, position);
			}

			case SHIP_LANDS_ON_ROCK ->
			{
				boardLayout.remove(position);
				setBack((Ship) placedEntity, position);
				//spawnRock();
			}

		}

		return this;
	}


	private Board setBack(Ship ship, Coordinate previousPosition)
	{
		var targetPosition = previousPosition;
		var pendingSteps = 2;

		var blockedByShipOrBorder = false;
		var hitAnObstacle = false;

		do
		{
			targetPosition = Direction.BACKWARD.appliedTo(targetPosition);
			pendingSteps -= 1;
			blockedByShipOrBorder = !isValidPositionForShip(targetPosition);
			hitAnObstacle = at(targetPosition).filter((ent)->ent.isMine()||ent.isRock()).isPresent();
		}
		while(pendingSteps > 0 && !blockedByShipOrBorder && !hitAnObstacle);
		
		if(blockedByShipOrBorder)
			{ boardLayout.put(Direction.FORWARD.appliedTo(targetPosition), ship); }
		else if(hitAnObstacle)
			{ placeEntity(targetPosition, ship); }
		else if(pendingSteps == 0)
			{ boardLayout.put(targetPosition, ship); }

		return this;
	}


	private boolean positionIsInBounds(Coordinate coordinate)
	{
		return coordinate.lane() >= 1
				&& coordinate.lane() <= width
				&& coordinate.progress() >= 1
				&& coordinate.progress() <= length;
	}

	Optional<Entity> at(Coordinate coordinate)
	{
		return Optional.ofNullable(boardLayout.get(coordinate));
	}

	private Board clear(Coordinate coordinate)
	{
		boardLayout.remove(coordinate);
		return this;
	}

	public T2<Coordinate, Ship> findShip(int playerID)
	{
		for(var entry : boardLayout.entrySet())
		{
			if(entry.getValue().isShip(playerID))
				{ return new T2<>(entry.getKey(), (Ship) entry.getValue()); }
		}

		throw new RuntimeException("Asked for ship that is not on board.");
	}

	private Optional<Ship> shipAt(Coordinate coordinate)
	{
		return this
				.at(coordinate)
				.filter(Entity::isShip)
				.map((ent) -> (Ship) ent);
	}

	private Optional<Entity> obstacleAt(Coordinate coordinate)
	{
		return this
				.at(coordinate)
				.filter(Entity::isObstacle);
	}

}
