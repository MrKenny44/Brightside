package org.model.board;

import java.util.Random;
import java.util.random.RandomGenerator;

public class BalancedRockSpawner implements RockSpawner
{
	public transient RandomGenerator random = new Random();

	@Override
	public Board spawnRock(Board board)
	{
		var shouldMessWithFirstPlayer = random.nextBoolean();

		int minProgressToSpawnOn = shouldMessWithFirstPlayer
				? highestProgress(board)
				: lowestProgress(board);

		return spawnRockAhead(board, minProgressToSpawnOn, random);
	}
}
