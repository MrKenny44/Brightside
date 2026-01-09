package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.LayMinesMove;
import org.model.moves.Move;

import java.util.List;

/**
 * Helper Klasse für Strategietypen auf Basis von heuristischen Analysen.
 */
public class EvaluationUtils
{

	private EvaluationUtils()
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
    static int evaluatePositionBehind(MatchSimulation simulation)
    {
        Coordinate playerPosition = simulation.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()-1);
        if(simulation.boardLayout().containsKey(entityPosition))
        {
            Entity entity = simulation.boardLayout().get(entityPosition);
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
            if(simulation.boardLayout().containsKey(entityPosition))
            {
                Entity entity = simulation.boardLayout().get(entityPosition);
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
    static int evaluatePositionsInFront(MatchSimulation simulation)
    {
        Coordinate playerPosition = simulation.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()+1);
        if(simulation.boardLayout().containsKey(entityPosition))
        {
            Entity entity = simulation.boardLayout().get(entityPosition);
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
            if(simulation.boardLayout().containsKey(entityPosition))
            {
                Entity entity = simulation.boardLayout().get(entityPosition);
                if(entity.isShip())
                {
                    return -1;
                }
            }
        }
        return 0;
    }

    static int evaluateEndPositionIfMoved(MatchSimulation preMove, MatchSimulation postMove)
    {
        Coordinate positionBefore = preMove.currentPlayerPosition();
        Coordinate positionAfter = postMove.currentPlayerPosition();
        int score = 0;

        if(!positionBefore.equals(positionAfter))
        {
            score += evaluatePositionBehind(postMove);
            score += evaluatePositionsInFront(postMove);
        }

        return score;
    }

    public static int evaluateEndPosition(MatchSimulation simulation)
    {
        int score = 0;
        score += evaluatePositionBehind(simulation);
        score += evaluatePositionsInFront(simulation);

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


    static boolean isWinningMove(MatchSimulation preMove, MatchSimulation postMove)
    {
    	var ownID = preMove.getCurrentPlayer();
    	return !preMove.getWinnerIDs().contains(ownID) && postMove.getWinnerIDs().contains(ownID);
    }

    static boolean moveIsResponsibleForEnemyWin(MatchSimulation preMove, MatchSimulation postMove)
    {
    	return !isWinningMove(preMove, postMove)
    		&& postMove.getWinnerIDs().size() > preMove.getWinnerIDs().size();
    }

    static int progressGain(MatchSimulation preMove, MatchSimulation postMove)
    {
        Coordinate positionBefore = preMove.currentPlayerPosition();
        Coordinate positionAfter = postMove.currentPlayerPosition();
        return positionAfter.progress() - positionBefore.progress();
    }

    static boolean entityAt(MatchSimulation simulation, Coordinate position)
    {
        return simulation.boardLayout().containsKey(position);
    }

    static boolean shipAt(MatchSimulation simulation, Coordinate position)
    {
        return simulation.boardLayout().containsKey(position)
            && simulation.boardLayout().get(position).isShip();
    }

    static boolean mineAt(MatchSimulation simulation, Coordinate position)
    {
        return simulation.boardLayout().containsKey(position)
            && simulation.boardLayout().get(position).isMine();
    }

    static boolean rockAt(MatchSimulation simulation, Coordinate position)
    {
        return simulation.boardLayout().containsKey(position)
            && simulation.boardLayout().get(position).isRock();
    }

    static int entityCount(List<Coordinate> positions, MatchSimulation simulation)
    {
        int hitCount = 0;
        for (Coordinate coordinate : positions)
        {
            if (entityAt(simulation, coordinate))
            {
                hitCount++;
            }
        }
        return hitCount;
    }

}
