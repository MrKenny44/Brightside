package org.model;

import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.util.T2;

import java.util.*;

public class Board
{

	final int length;
	final int width;

	final HashMap<Coordinate, Entity> boardLayout = new HashMap<>();

	private Board(int length, int width)
	{
		this.length = length;
		this.width = width;
	}

	Board()
	{
		this(10, 5);
	}

	public HashMap<Coordinate, Entity> boardLayout()
	{
		return this.boardLayout;
	}

	public boolean isEmpty()
	{
		return boardLayout.isEmpty();
	}

	private boolean shipCanMoveTo(Coordinate target)
	{
		var targetIsOccupiedByOtherShip = at(target).filter(Entity::isShip).isEmpty();
		return targetIsOccupiedByOtherShip && positionIsInBounds(target);
	}

	public Board prepared()
	{
		return this.placeEntity(new Coordinate(2,1), new Ship(0))
				.placeEntity(new Coordinate(3,1), new Ship(1))
				.placeEntity(new Coordinate(4,1), new Ship(2));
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
			blockedByShipOrBorder = !shipCanMoveTo(targetPosition);
			hitAnObstacle = at(targetPosition).filter((ent)->ent.isMine()||ent.isRock()).isPresent();
		} while(pendingSteps > 0 && !blockedByShipOrBorder && !hitAnObstacle);
		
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

	private Board afterPlaying(int playerID, Card card)
	{
		throw new RuntimeException("Under construction.");
	}

	Board afterMove(Card card, int playerID)
	{
		return card.playOn(this, playerID);
	}

	/*
	public T2<Board, Boolean> afterMoving(int playerID, Direction[] movements)
	{
		var coord_ship = findShip(playerID);
		var originCoord = coord_ship.e1();
		var movedShip = coord_ship.e2();

		var failure = new T2<>(this, false);

		if(movements.length == 0)
			{ return failure; }

		var targetCoordinates = new Coordinate[movements.length];
		targetCoordinates[0] = movements[0].appliedTo(originCoord);

		for(int i=1; i<movements.length; i++)
		{
			targetCoordinates[i] = movements[i].appliedTo(targetCoordinates[i-1]);
		}

		var movementCollidesWithOtherShip = Arrays.stream(targetCoordinates)
				.anyMatch((target) -> shipAt(target).isPresent());

		if(movementCollidesWithOtherShip)
			{ return failure; }
		else
		{
			//TODO actually do the thing
			return failure;
		}
	}*/

	public T2<Board, Boolean> afterMoving(int playerID, Direction direction)
	{
		var origin_ship = findShip(playerID);
		var origin = origin_ship.e1();
		var movedShip = origin_ship.e2();

		var failure = new T2<>(this, false);

		var target = direction.appliedTo(origin);


		if(!shipCanMoveTo(target))
			{ return failure; }
		else
		{
			this
				.clear(origin)
				.placeEntity(target, movedShip);

			return new T2<>(this, true);
		}

	}

	public T2<Board, Boolean> afterManeuvering(int playerID, Direction direction)
	{
		throw new RuntimeException("Under construction.");
	}

	public T2<Board, Boolean> afterShooting(int playerID, Direction direction)
	{
		throw new RuntimeException("Under construction.");
	}

	public T2<Board, Boolean> afterLayingMines(int playerID, Coordinate[] targets)
	{
		throw new RuntimeException("Under construction.");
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

	private Board afterLayingMines(int playerID, List<Coordinate> coordinates)
	{
		return null;
	}
}
