package org.model;

import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.util.T2;

import java.util.*;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author
 */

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

	public Board prepared()
	{
		return this.putEntity(new Coordinate(2,1), new Ship(0))
				.putEntity(new Coordinate(3,1), new Ship(1))
				.putEntity(new Coordinate(4,1), new Ship(2));
	}

	Board putEntity(Coordinate coord, Entity entity)
	{
		if(entity.isRock() && coord.lane() == 1)
			{ return this; }
		else if(this.coordIsInBounds(coord))
		{
			this.boardLayout.put(coord, entity);
			return this;
		}
		else
			{ return this; }
	}

	private boolean coordIsInBounds(Coordinate coordinate)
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
		return null;
	}

	Board afterMove(Card card, int playerID)
	{
		return card.playOn(this, playerID);
	}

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
	}

	public T2<Board, Boolean> afterMoving(int playerID, Direction direction)
	{
		var coord_ship = findShip(playerID);
		var originCoord = coord_ship.e1();
		var movedShip = coord_ship.e2();

		var failure = new T2<>(this, false);

		var targetCoordinate = direction.appliedTo(originCoord);


		if(!this.coordIsInBounds(targetCoordinate))
			{ return failure; }
		else if(shipAt(targetCoordinate).isPresent())
			{ return failure; }
		else
		{
			this
				.clear(originCoord)
				.putEntity(targetCoordinate, movedShip);

			return new T2<>(this, true);
		}

	}

	/*public T2<Board, Boolean> afterManeuvering(int playerID, Direction direction)
	{
		throw new RuntimeException("Not implemented yet.");
	}*/


	private Board clear(Coordinate coordinate)
	{
		boardLayout.remove(coordinate);
		return this;
	}

	private T2<Coordinate, Ship> findShip(int playerID)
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
