package org.model;

import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.util.T2;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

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


	public class Coord
	{
		int lane;
		int progress;

		private Coord(int lane, int progress)
		{
			this.lane = lane;
			this.progress = progress;
		}
	}

	public Optional<Coord> coordinate(int lane, int progress)
	{
		if(lane >= 1 && lane <= width && progress >= 1 && progress <= length)
			{ return Optional.of(new Coord(lane, progress)); }
		else
			{ return Optional.empty(); }
	}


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
		this.boardLayout.put(coord, entity);
		return this;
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

	private T2<Board, Boolean> afterMoving(int playerID, Coordinate targetCoordinate)
	{
		//if (shipAt(targetCoordinate).isPresent())
		{
			return new T2<>(this, false);
		}
		//else if ()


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
