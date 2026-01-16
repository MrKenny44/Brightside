package org.model.player.strategy.evaluation_utils;

import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.MatchSimulation;
import org.util.T2;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.model.player.strategy.evaluation_utils.CoordinateUtils.shipAt;

public final class PositionUtils
{

	private PositionUtils()
	{

	}

	public static int playerProgressGain(MatchSimulation preMove, MatchSimulation postMove)
	{
		Coordinate positionBefore = preMove.currentPlayerPosition();
		Coordinate positionAfter = postMove.currentPlayerPosition();
		return progressDifference(positionBefore, positionAfter);
	}

	public static int progressDifference(Coordinate start, Coordinate end)
	{
		return end.progress() - start.progress();
	}

	public static int laneDifference(Coordinate start, Coordinate end)
	{
		return end.lane() - start.lane();
	}

	public static boolean hasObstacleInLane(Coordinate position,
									 MatchSimulation simulation, int laneRange)
	{
		for (Coordinate obstacle : simulation.boardLayout().keySet())
		{
			if (obstacle.lane() == position.lane()
				&& obstacle.progress() > position.progress()
				&& obstacle.progress() <= (position.progress() + laneRange))
			{
				return true;
			}
		}
		return false;
	}

	public static Map<Integer, Coordinate> playerPositions(List<Integer> excludedIds,
														   MatchSimulation simulation)
	{
		HashMap<Integer, Coordinate> playerPositions = new HashMap<>();
		Map<Coordinate, Entity> boardLayout = simulation.boardLayout();
		for (Coordinate c :  boardLayout.keySet())
		{
			if(shipAt(simulation, c))
			{
				int shipID = ((Ship) boardLayout.get(c)).playerID();
				if(!excludedIds.contains(shipID))
				{
					playerPositions.put(shipID, c);
				}
			}
		}
		return playerPositions;
	}

	public static T2<Integer, Coordinate> mostProgressedPlayer(MatchSimulation simulation)
	{
		Map<Integer, Coordinate> positions
			= playerPositions(List.of(simulation.getCurrentPlayer()), simulation);

		Map.Entry<Integer, Coordinate> mostProgressed
			= positions.entrySet()
				.stream()
				.max(Comparator
					.comparingInt((Map.Entry<Integer, Coordinate> e) -> e.getValue().progress())
					.thenComparingInt(e -> e.getValue().lane()))
				.orElseThrow();
		return new T2<>(mostProgressed.getKey(), mostProgressed.getValue());
	}


}
