package org.model.board;

import java.util.Random;
import java.util.random.RandomGenerator;

public class MeanRockSpawner implements RockSpawner
{
    public transient RandomGenerator random = new Random();

    public Board spawnRock(Board board)
    {
        throw new RuntimeException("Under construction.");
    }
}
