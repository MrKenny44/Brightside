package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;

public interface HeuristicEvaluation
{

    int winningScore = 1000;
    int cardPlayedFactor = 1;

    default boolean avoidedObstacle(Coordinate previousPosition,
                                    Coordinate currentPosition,
                                    MoveResolver simulationBoard,
                                    int obstacleRange)
    {
        return hasObstacleInLane(previousPosition.lane(), previousPosition.progress(),
                simulationBoard, obstacleRange)
                && !hasObstacleInLane(currentPosition.lane(), currentPosition.progress(),
                simulationBoard, obstacleRange);
    }

    default boolean movedToObstacle(Coordinate previousPosition, Coordinate currentPosition,
                                    MoveResolver simulationBoard, int obstacleRange)
    {
        return !hasObstacleInLane(previousPosition.lane(), previousPosition.progress(),
                simulationBoard, obstacleRange)
                && hasObstacleInLane(currentPosition.lane(), currentPosition.progress(),
                simulationBoard, obstacleRange);
    }

    default boolean hasObstacleInLane(int playerLane, int playerProgress,
                                      MoveResolver simulation, int obstacleRange)
    {
        for (Coordinate obstacle : simulation.boardLayout().keySet())
        {
            if (obstacle.lane() == playerLane
                    && obstacle.progress() > playerProgress
                    && obstacle.progress() <= (playerProgress + obstacleRange))
            {
                return true;
            }
        }
        return false;
    }

    default boolean isWinningMove(MatchSimulation previous, MatchSimulation current)
    {
        return previous.getCurrentPlayer() != current.getCurrentPlayer();
    }

    default boolean moveIsResponsibleForEnemyWin(MatchSimulation previous, MatchSimulation current)
    {
        return previous.getCurrentPlayer() == current.getCurrentPlayer()
                && previous.getBoard().winners().size() < current.getBoard().winners().size();
    }

}
