package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.Match;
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
    static int evaluatePositionBehind(Match match)
    {
        Coordinate playerPosition = match.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()-1);
        if(match.board().boardLayout().containsKey(entityPosition))
        {
            Entity entity = match.board().boardLayout().get(entityPosition);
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
            if(match.board().boardLayout().containsKey(entityPosition))
            {
                Entity entity = match.board().boardLayout().get(entityPosition);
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
    static int evaluatePositionsInFront(Match match)
    {
        Coordinate playerPosition = match.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()+1);
        if(match.board().boardLayout().containsKey(entityPosition))
        {
            Entity entity = match.board().boardLayout().get(entityPosition);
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
            if(match.board().boardLayout().containsKey(entityPosition))
            {
                Entity entity = match.board().boardLayout().get(entityPosition);
                if(entity.isShip())
                {
                    return -1;
                }
            }
        }
        return 0;
    }

    static int evaluateEndPositionIfMoved(Match previous, Match current)
    {
        Coordinate positionBefore = previous.currentPlayerPosition();
        Coordinate positionAfter = current.currentPlayerPosition();
        int score = 0;

        if(!positionBefore.equals(positionAfter))
        {
            score += evaluatePositionBehind(current);
            score += evaluatePositionsInFront(current);
        }

        return score;
    }

    public static int evaluateEndPosition(Match match)
    {
        int score = 0;
        score += evaluatePositionBehind(match);
        score += evaluatePositionsInFront(match);

        return score;
    }

    public static int calculateRiskLevel(int scoreOfEndPosition)
    {
        // positive NO RISK
        if(scoreOfEndPosition >= 0)
        {
            return 1;
        }
        // -5 to -1 LOW RISK
        if(scoreOfEndPosition >= -5)
        {
            return 2;
        }
        // -10 to -6 MEDIUM RISK
        if(scoreOfEndPosition >= -10)
        {
            return 3;
        }
        // -15 to -11 HIGH RISK
        if(scoreOfEndPosition >= -15)
        {
            return 4;
        }
        // < -15 VERY HIGH RISK
        return 5;
    }


    static boolean isWinningMove(MatchSimulation previous, MatchSimulation current)
    {
    	var ownID = previous.getCurrentPlayer();
    	return !previous.getWinnerIDs().contains(ownID) && current.getWinnerIDs().contains(ownID);
    }

    static boolean moveIsResponsibleForEnemyWin(MatchSimulation previous, MatchSimulation current)
    {
    	return !isWinningMove(previous, current)
    		&& current.getWinnerIDs().size() > previous.getWinnerIDs().size();
    }



}
