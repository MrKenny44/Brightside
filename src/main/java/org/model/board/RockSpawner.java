package org.model.board;

import org.model.entities.Rock;

import java.util.random.RandomGenerator;

interface RockSpawner
{
    Board spawnRock(Board board);

    default Board spawnAhead(Board board, int minProgress, RandomGenerator random)
    {
        var maxLane = board.maxLane();
        var maxProgress = board.maxProgress();

        Coordinate targetCoordinate;

        do
        {
            var targetLane = random.nextInt(maxLane) + 1;
            var targetProgress = random.nextInt(maxProgress - minProgress) + minProgress + 1;

            targetCoordinate = new Coordinate(targetLane, targetProgress);
        }
        while(board.at(targetCoordinate).isPresent());

        return board.placeEntity(targetCoordinate, new Rock());
    }
}
