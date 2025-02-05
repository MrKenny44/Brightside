package org.model.board;


import java.util.Random;
import java.util.random.RandomGenerator;

public class RandomRockSpawner implements RockSpawner
{
    public transient RandomGenerator random = new Random();

    public Board spawnRock(Board board)
    {
        return spawnRockAhead(board, lowestProgress(board), random);
    }
}
