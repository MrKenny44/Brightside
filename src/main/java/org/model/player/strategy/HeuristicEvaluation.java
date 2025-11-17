package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.MatchSimulation;

/**
 * Helper Klasse für Strategietypen auf Basis von heuristischen Analysen.
 */
public class HeuristicEvaluation
{

	private HeuristicEvaluation()
	{}

    public static final int winningScore = 1000;
    public static final int cardPlayedFactor = 1;

    static boolean hasObstacleInLane(int playerLane, int playerProgress,
									 Board simulation, int obstacleRange)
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

    // entity -> player
    static int evaluatePositionBehind(MatchSimulation current)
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
                    case Rock _, Mine _ -> -10;
                    case Ship _ -> 2;
                };
            }
        }
        return 0;
    }

    // player -> entity
    static int evaluatePositionsInFront(MatchSimulation current)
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


    static boolean isWinningMove(MatchSimulation previous, MatchSimulation current)
    {
    	var ownID = previous.getCurrentPlayer();
    	return previous.getWinners().stream().noneMatch(p -> p.getPlayerID() == ownID)
    		&& current.getWinners().stream().anyMatch(p -> p.getPlayerID() == ownID);
    }

    static boolean moveIsResponsibleForEnemyWin(MatchSimulation previous, MatchSimulation current)
    {
    	return !isWinningMove(previous, current)
    	&& current.getWinners().size() > previous.getWinners().size();
        /*return previous.getCurrentPlayer() == current.getCurrentPlayer()
                && previous.getWinners().size() < current.getWinners().size();*/
    }

}
