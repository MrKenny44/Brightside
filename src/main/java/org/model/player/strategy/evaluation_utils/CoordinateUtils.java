package org.model.player.strategy.evaluation_utils;

import org.model.board.Coordinate;
import org.model.match.MatchSimulation;

import java.util.List;

public final class CoordinateUtils
{

	private CoordinateUtils()
	{

	}

	public static boolean entityAt(MatchSimulation simulation, Coordinate position)
	{
		return simulation.boardLayout().containsKey(position);
	}

	public static boolean shipAt(MatchSimulation simulation, Coordinate position)
	{
		return simulation.boardLayout().containsKey(position)
			&& simulation.boardLayout().get(position).isShip();
	}

	public static boolean mineAt(MatchSimulation simulation, Coordinate position)
	{
		return simulation.boardLayout().containsKey(position)
			&& simulation.boardLayout().get(position).isMine();
	}

	public static boolean rockAt(MatchSimulation simulation, Coordinate position)
	{
		return simulation.boardLayout().containsKey(position)
			&& simulation.boardLayout().get(position).isRock();
	}

	public static int entityCountOf(List<Coordinate> positions, MatchSimulation simulation)
	{
		int entities = 0;
		for (Coordinate coordinate : positions)
		{
			if (entityAt(simulation, coordinate))
			{
				entities++;
			}
		}
		return entities;
	}

	public static int manhattanDistance(Coordinate a, Coordinate b)
	{
		return Math.abs(a.lane() - b.lane())
			+ Math.abs(a.progress() - b.progress());
	}


}
