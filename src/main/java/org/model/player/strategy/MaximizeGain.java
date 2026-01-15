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
import org.util.UnderConstruction;

import java.util.List;

import static org.model.player.strategy.EvaluationUtils.*;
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
    private final int progressFactor = 5;

    // positive influences on score
    private final int mineHitFactor = 3;


    final int laneBoundsLayMines = 2;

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


        int costOfCard = -progressFactor;
        Score score = switch (move)
        {
            case ForwardMove _ -> evaluateForwardMove(move, preMove, postMove);
            case BroadsideMove _ -> evaluateBroadsideMove(preMove, postMove);
            case HookMove _ -> evaluateHookMove(preMove, postMove);
            case LayMinesMove _ -> evaluateLayMinesMove(move, preMove);
            case ManeuverMove _
                    -> evaluateNonLinearMovement(preMove, postMove, 2 * costOfCard);
            case RamMove _, SteerMove _
                    -> evaluateNonLinearMovement(preMove, postMove, costOfCard);
			case CheatSkipToFinishLine _ ->
				throw new UnderConstruction("Cannot evaluate cheat move for now.");
        };

        score.decrement(); // play card factor
        score.add(evaluateEndPositionIfMoved(preMove, postMove)); // influence of endposition
        //score += evaluateEndPositionIfMoved(preMove, postMove);
        return score;
    }

    @Override
    public List<IncompleteMove> pruneMoves(List<IncompleteMove> candidates,
                                           MatchSimulation simulatedState)
    {
        int leftBound = simulatedState.currentPlayerPosition().lane() - laneBoundsLayMines;
        int rightBound = simulatedState.currentPlayerPosition().lane() + laneBoundsLayMines;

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
        score.influenceScoreBy(progressGain * progressFactor);
        //int score = (progressGain * progressFactor) - cardPlayedFactor;
        if(progressGain <= 0)
        {
            //int costOfCard = targetsOf(move, preMove).length * progressFactor;
            int costOfCard = -(targetsOf(move, preMove).length * progressFactor);
            score.influenceScoreBy(costOfCard);
            //score -= costOfCard;
        }
        return score;
    }


    private Score evaluateBroadsideMove(MatchSimulation preMove, MatchSimulation postMove)
    {
        Score score  = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
        //int score = (progressGain * progressFactor) - cardPlayedFactor;
        score.influenceScoreBy(progressGain * progressFactor);

        // If already in front of ship -> It's unnecessary to move away
        int positionBehindCheck = evaluatePositionBehind(preMove);
        if(positionBehindCheck > 0)
        {
            //score -= positionBehindCheck;
            score.influenceScoreBy(-positionBehindCheck);
        }
        return score;
    }

    private Score evaluateHookMove(MatchSimulation preMove, MatchSimulation postMove)
    {
        Score score = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
        //int score = (progressGain * progressFactor) - cardPlayedFactor;
        score.influenceScoreBy(progressGain * progressFactor);
        if(progressGain <= 0)
        {
            int costOfCard = -(2 * progressFactor);
            //score *= costOfCard;
            score.influenceScoreBy(costOfCard);
        }
        return score;
    }

    private Score evaluateLayMinesMove(Move move, MatchSimulation preMove)
    {
        Score score = new Score();
        Coordinate[] targets = targetsOf(move, preMove);
        int entityHits = entityCount(List.of(targets), preMove);
        //int score = mineHitFactor * entityHits - cardPlayedFactor;
        score.influenceScoreBy(mineHitFactor * entityHits);
        int costOfObstacle = -(targets.length - entityHits);
        //score -= costOfObstacle;
        score.influenceScoreBy(costOfObstacle);
        return score;
    }

    private Score evaluateNonLinearMovement(MatchSimulation preMove, MatchSimulation postMove,
                                          int costOfCard)
    {
        Score score = new Score();
        int progressGain = playerProgressGain(preMove, postMove);
       // int score = (progressGain * progressFactor) - cardPlayedFactor;
        score.influenceScoreBy(progressGain * progressFactor);
        if (progressGain <= 0)
        {
            //score -= costOfCard; // cost of card
            score.influenceScoreBy(costOfCard);
        }
        return score;
    }

    private Score evaluateEndPositionIfMoved(MatchSimulation preMove, MatchSimulation postMove)
    {
        Coordinate positionBefore = preMove.currentPlayerPosition();
        Coordinate positionAfter = postMove.currentPlayerPosition();
        //int score = 0;

        Score score = new Score();
        if(!positionBefore.equals(positionAfter))
        {
            //score += evaluatePositionBehind(postMove);
            //score += evaluatePositionsInFront(postMove);
            score.influenceScoreBy(evaluatePositionBehind(postMove));
            score.influenceScoreBy(evaluatePositionsInFront(postMove));
        }

        return score;
    }

    private int evaluatePositionBehind(MatchSimulation simulation)
    {
        Coordinate playerPosition = simulation.currentPlayerPosition();
        Coordinate entityPosition = new Coordinate(playerPosition.lane(),
            playerPosition.progress()-1);
        if(entityAt(simulation, entityPosition))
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
            if(entityAt( simulation, entityPosition))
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
    private int evaluatePositionsInFront(MatchSimulation simulation)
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

}
