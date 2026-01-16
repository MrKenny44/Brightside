package org.model.player.strategy;

import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.moves.IncompleteMove;
import org.model.board.Coordinate;
import org.model.cards.LayMines;
import org.model.match.MatchSimulation;
import org.model.moves.*;

import java.util.List;

import static org.model.player.strategy.evaluation_utils.MoveUtils.*;
import static org.model.player.strategy.evaluation_utils.PositionUtils.*;
import static org.model.player.strategy.evaluation_utils.CoordinateUtils.*;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie definiert das spielerische Verhalten eines Computergegners. Dahingehend
 * durchlaufen mögliche Spielzüge einen Evaluierungsprozess, nachdem die Eignung des Spielzugs
 * innerhalb dieser Verhaltensstrategie bewertet wird.</p>
 *
 * <p>Diese Variante zielt darauf ab, Entscheidungen zu treffen, die dem Spieler möglichst großen
 * Spielfeld-Fortschritt ermöglichen. Die Interaktion mit anderen Spielern soll dabei minimal
 * gehalten werden, interaktive Karten sollen, wenn möglich, nur zur eigenen
 * Fortschrittsverbesserung eingesetzt werden. Außerdem sollen Karten die eigene Endposition auf
 * dem Spielfeld nach einem Zug berücksichtigen, sodass risikoreiche Postionen vermieden werden.
 * </p>
 */
public class MaximizeGain implements BotStrategy
{

    // influences score based on gained progress
    private static final int PROGRESS_FACTOR = 5;

    // positive influences on score
    private static final int MINE_HIT = 3;


    private static final int LAY_MINES_LANE_RADIUS = 2;

    @Override
    public Score evaluateMove(Move move, MatchSimulation preMove, MatchSimulation postMove)
    {

        if(isWinningMove(preMove, postMove))
        {
            return Score.win();
        }

        if(moveIsResponsibleForEnemyWin(preMove, postMove))
        {
            return Score.loss();
        }


        int cardCost = PROGRESS_FACTOR;
        Score score = switch (move)
        {
            case ForwardMove _ -> evaluateForwardMove(move, preMove, postMove);
            case BroadsideMove _ -> evaluateBroadsideMove(preMove, postMove);
            case HookMove _ -> evaluateHookMove(preMove, postMove);
            case LayMinesMove _ -> evaluateLayMinesMove(move, preMove);
            case ManeuverMove _
                    -> evaluateNonLinearMovement(preMove, postMove, 2 * cardCost);
            case RamMove _, SteerMove _
                    -> evaluateNonLinearMovement(preMove, postMove, cardCost);
			case CheatSkipToFinishLine _ ->
				Score.win();
        };

        score.decrement(); // play card factor
        score.add(evaluateEndPositionIfMoved(preMove, postMove)); // influence of endposition
        return score;
    }

    @Override
    public List<IncompleteMove> pruneMoves(List<IncompleteMove> candidates,
                                           MatchSimulation simulatedState)
    {
        int leftBound = simulatedState.currentPlayerPosition().lane() - LAY_MINES_LANE_RADIUS;
        int rightBound = simulatedState.currentPlayerPosition().lane() + LAY_MINES_LANE_RADIUS;

        return candidates.stream()
            .filter(move ->
            {
                // keep all non laymines moves
                if (move.chosenCard().isEmpty()
                    || !(move.chosenCard().get() instanceof LayMines))
                {
                    return true;
                }

                // only keep lay mines moves in defined bounds
                for (Coordinate target : move.targets())
                {
                    if (target.lane() < leftBound || target.lane() > rightBound)
                    {
                        return false;
                    }
                }

                return true;
            })
            .toList();
    }


    private Score evaluateForwardMove(Move move, MatchSimulation preMove, MatchSimulation postMove)
    {
        Score score = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
        int possibleReward = Math.abs(progressGain * PROGRESS_FACTOR);
        int cardCost = targetsOf(move, preMove).length * PROGRESS_FACTOR;
        int possiblePenalty = possibleReward + cardCost;
        score.rewardIfAboveOtherwisePenalize(progressGain, 0,
            possibleReward, possiblePenalty);
        return score;
    }


    private Score evaluateBroadsideMove(MatchSimulation preMove, MatchSimulation postMove)
    {
        Score score  = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
        int possibleReward = Math.abs(progressGain * PROGRESS_FACTOR);
        score.rewardIfAboveOtherwisePenalize(progressGain, 0,
            possibleReward, possibleReward);

        // If already in front of ship -> It's unnecessary to move away
        Score positionBehindCheck = evaluatePositionBehind(preMove);
        if(positionBehindCheck.score() > 0)
        {
            score.penalizeBy(positionBehindCheck.score());
        }
        return score;
    }



    private Score evaluateHookMove(MatchSimulation preMove, MatchSimulation postMove)
    {
        Score score = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
        int possibleReward = Math.abs(progressGain * PROGRESS_FACTOR);
        int cardCost = 2 * PROGRESS_FACTOR;
        int possiblePenalty = possibleReward + cardCost;
        score.rewardIfAboveOtherwisePenalize(progressGain, 0,
            possibleReward, possiblePenalty);
        return score;
    }

    private Score evaluateLayMinesMove(Move move, MatchSimulation preMove)
    {
        Score score = new Score();
        Coordinate[] targets = targetsOf(move, preMove);
        int entityHits = entityCountOf(List.of(targets), preMove);
        int costOfObstacle = targets.length - entityHits;
        score.rewardBy(entityHits * MINE_HIT);
        score.penalizeBy(costOfObstacle);
        return score;
    }

    private Score evaluateNonLinearMovement(MatchSimulation preMove, MatchSimulation postMove,
                                          int cardCost)
    {
        Score score = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
        int possibleReward = Math.abs(progressGain * PROGRESS_FACTOR);
        int possiblePenalty = possibleReward + cardCost;
        score.rewardIfAboveOtherwisePenalize(progressGain, 0,
            possibleReward, possiblePenalty);
        return score;
    }

    private Score evaluateEndPositionIfMoved(MatchSimulation preMove, MatchSimulation postMove)
    {
        Coordinate positionBefore = preMove.currentPlayerPosition();
        Coordinate positionAfter = postMove.currentPlayerPosition();

        Score score = new Score();
        if(!positionBefore.equals(positionAfter))
        {
            score.add(evaluatePositionBehind(postMove));
            score.add(evaluatePositionsInFront(postMove));
        }

        return score;
    }

    private Score evaluatePositionBehind(MatchSimulation simulation)
    {
        Score score = new Score();
        Coordinate playerPosition = simulation.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
            playerPosition.progress()-1);
        if(entityAt(simulation, entityPosition))
        {
            Entity entity = simulation.boardLayout().get(entityPosition);
            switch (entity)
            {
                case Rock _ , Mine _ -> score.penalizeDefault();
                case Ship _ -> score.rewardDefault();
            };
        }
        else
        {
            entityPosition = new Coordinate(playerPosition.lane(),
                playerPosition.progress()-2);
            if(entityAt( simulation, entityPosition))
            {
                Entity entity = simulation.boardLayout().get(entityPosition);
                switch (entity)
                {
                    case Rock _, Mine _ -> score.penalizeBy(10);
                    case Ship _ -> score.rewardBy(2);
                };
            }
        }
        return score;
    }

    // player -> entity
    private Score evaluatePositionsInFront(MatchSimulation simulation)
    {
        Score score = new Score();
        Coordinate playerPosition = simulation.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
            playerPosition.progress()+1);
        if(simulation.boardLayout().containsKey(entityPosition))
        {
            Entity entity = simulation.boardLayout().get(entityPosition);
            switch (entity)
            {
                case Rock _ -> score.decrement();
                case Mine _ -> score.penalizeBy(10);
                case Ship _ -> score.penalizeBy(4);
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
                    score.decrement();
                }
            }
        }
        return score;
    }

}
