package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.moves.Move;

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


    /*
    direkt hinter mine                         -10
    direkt hinter player hook, breitseite, mine, ram  -2
    2 hinter player breitseite 1/2, mine 1/2     -1
    direkt hinter rock                         -1
    */

    /*
    vor einem schiff  +5
    vor einem rock/mine -5
     */

    default int evaluatePositionBehind(MatchSimulation current)
    {
        Coordinate playerPosition = current.getCurrentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()-1);
        if(current.getBoard().boardLayout().containsKey(entityPosition))
        {
            Entity entity = current.getBoard().boardLayout().get(entityPosition);
            return switch (entity)
            {
                case Rock _ , Mine _ -> -5;
                case Ship _ -> 5;
                default -> 0;
            };
        }
        else
        {
            entityPosition = new Coordinate(playerPosition.lane(),
                    playerPosition.progress()-2);
            if(current.getBoard().boardLayout().containsKey(entityPosition))
            {
                Entity entity = current.getBoard().boardLayout().get(entityPosition);
                return switch (entity)
                {
                    case Rock _ -> -10;
                    case Ship _ -> 2;
                    default -> 0;
                };
            }
        }
        return 0;
    }

    default int evaluatePositionsInFront(MatchSimulation current)
    {
        Coordinate playerPosition = current.getCurrentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()+1);
        if(current.getBoard().boardLayout().containsKey(entityPosition))
        {
            Entity entity = current.getBoard().boardLayout().get(entityPosition);
            return switch (entity)
            {
                case Rock _ -> -1;
                case Mine _ -> -10;
                case Ship _ -> -4;
                default -> 0;
            };
        }
        else
        {
            entityPosition = new Coordinate(playerPosition.lane(),
                    playerPosition.progress()+2);
            if(current.getBoard().boardLayout().containsKey(entityPosition))
            {
                Entity entity = current.getBoard().boardLayout().get(entityPosition);
                if(entity.isShip())
                {
                    return -1;
                }
            }
        }
        return 0;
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
