package org.model.board;

import java.util.Random;
import java.util.random.RandomGenerator;

public class BalancedRockSpawner implements RockSpawner
{
    public transient RandomGenerator random = new Random();

    @Override
    public Board spawnRock(Board board)
    {
        var boardLayout = board.boardLayout();
        var shouldMessWithFirstPlayer = random.nextBoolean();
        int minProgress;

        if(shouldMessWithFirstPlayer)
        {
            minProgress
                    = boardLayout.entrySet().stream()
                    .filter((entry) -> entry.getValue().isShip())
                    .map((entry) -> entry.getKey().progress())
                    .max(Integer::compare) //pick the highest progress achieved by a player
                    .orElse(1);
        }
        else
        {
            minProgress
                    = boardLayout.entrySet().stream()
                    .filter((entry) -> entry.getValue().isShip())
                    .map((entry) -> entry.getKey().progress())
                    .min(Integer::compare) //pick the highest progress achieved by a player
                    .orElse(1);
        }

        return spawnAhead(board, minProgress, random);
    }
}
