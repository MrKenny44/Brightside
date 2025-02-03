package org.model.board;

import org.model.entities.Rock;

import java.util.Random;
import java.util.random.RandomGenerator;

public class RandomRockSpawner implements RockSpawner
{
    public transient RandomGenerator random = new Random();

    public Board spawnRock(Board board)
    {

        var boardLayout = board.boardLayout();

        var lowestProgress
                = boardLayout.entrySet().stream()
                .filter((entry) -> entry.getValue().isShip())
                .map((entry) -> entry.getKey().progress())
                .min(Integer::compare)
                .orElse(1);

        return spawnAhead(board, lowestProgress, random);
    }
}
