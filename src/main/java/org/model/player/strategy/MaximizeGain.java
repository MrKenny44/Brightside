package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.ArrayList;
import java.util.List;

public class MaximizeGain implements BotStrategy, HeuristicEvaluation
{

    // negative influences on score
    private final int createdObstacleFactor = 5;

    // influences score based on gained progress
    private final int progressFactor = 5;

    // positive influences on score
    private final int avoidedObstacleFactor = 3;
    private final int mineHitFactor = 3;


    final int laneBoundsLayMines = 2;

    @Override
    public List<CardMoveRelation> findOptimalMoveSequence(Match match)
    {
        MatchSimulation matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSimulation, this);

        return moveTree.findSmartestMoves();
    }

    @Override
    public int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current)
    {

        if(isWinningMove(previous, current))
        {
            return winningScore;
        }

        if(moveIsResponsibleForEnemyWin(previous, current))
        {
            return -winningScore;
        }

        return switch (move)
        {
            case ForwardMove _ -> evaluateForwardMove(move, previous, current);
            case BroadsideMove _ -> evaluateBroadsideMove(previous, current);
            case HookMove _ -> evaluateHookMove(previous, current);
            case LayMinesMove _ -> evaluateLayMinesMove(move, previous);
            case ManeuverMove _ -> evaluateManeuverMove(previous, current);
            case RamMove _ -> evaluateRamMove(previous, current);
            case SteerMove _ -> evaluateSteerMove(previous, current);
            default -> throw new IllegalStateException("Unexpected value: " + move);
        };
    }

    @Override
    public int evaluateEndPosition(MatchSimulation current)
    {
        int score = 0;

        score += evaluatePositionBehind(current);
        score += evaluatePositionsInFront(current);
        return score;
    }

    @Override
    public List<Move> layMinesFilter(List<Move> all, MatchSimulation simulation)
    {
        int leftBound = simulation.getCurrentPlayerPosition().lane() - laneBoundsLayMines;
        int rightBound = simulation.getCurrentPlayerPosition().lane() + laneBoundsLayMines;
        List<Move> shortenedLayMinesMoves = new ArrayList<>();
        for (Move move : all)
        {
            int targetsInBoundCunter = 0;
            Coordinate[] targets = ((LayMinesMove) move).getTargets();
            for (Coordinate target : targets)
            {
                if(target.lane() >= leftBound && target.lane() <= rightBound)
                {
                    targetsInBoundCunter++;
                    if(targetsInBoundCunter == targets.length)
                    {
                        shortenedLayMinesMoves.add(move);
                        break;
                    }
                }
            }
        }
        return shortenedLayMinesMoves;
    }


    private int evaluateForwardMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if(progressDelta <= 0)
        {
            int costOfCard = ((ForwardMove) move).getDirections().length * progressFactor;
            score -= costOfCard;
        }
        return score;
    }

    private int calculateProgressDelta(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        return currentPosition.progress() - previousPosition.progress();
    }

    private int evaluateBroadsideMove(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        int progressDelta = calculateProgressDelta(previous, current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;

        // If already in front of ship -> It's unnecessary to move away
        int positionBehindCheck = evaluatePositionBehind(previous);
        if(positionBehindCheck > 0)
        {
            score -= positionBehindCheck;
        }
        /*if (avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score += avoidedObstacleFactor;
        }
        else */
        if (movedToObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score -= createdObstacleFactor;
        }
        return score;
    }

    private int evaluateHookMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous,current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if(progressDelta <= 0)
        {
            int costOfCard = 2 * progressFactor;
            score *= costOfCard;
        }
        return score;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous)
    {
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        int entityHits = countEntityHts(targets, previous);
        int costOfObstacle = targets.length - entityHits;
        return mineHitFactor * entityHits
                - costOfObstacle
                - cardPlayedFactor;
    }

    private int countEntityHts(Coordinate[] targets, MatchSimulation previous)
    {
        int hitCount = 0;
        for (Coordinate coordinate : targets)
        {
            if (previous.getBoard().boardLayout().get(coordinate) != null)
            {
                hitCount++;
            }
        }
        return hitCount;
    }


    //TODO: createdObstacle
    private int evaluateManeuverMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if (progressDelta == 0)
        {
            if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
            {
                score += avoidedObstacleFactor;
            }
            else
            {
                int costOfCard = 2 * progressFactor;
                score -= costOfCard;
            }
        }
        return score;
    }

    private int evaluateRamMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if (progressDelta == 0)
        {
            if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
            {
                score += avoidedObstacleFactor;
            }
            else
            {
                int costOfCard = progressFactor;
                score -= costOfCard;
            }
        }
        else if(progressDelta<0)
        {
            score -= progressFactor;
        }
        return score;
    }

    // 4 3 8 -2 1
    // -1 4 9

    //TODO: createdObstacle
    private int evaluateSteerMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int costOfCard = 0;
        if(progressDelta == 0)
        {
            costOfCard = progressFactor;
        }
        int score = (progressDelta * progressFactor) - cardPlayedFactor - costOfCard;
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        if (movedToObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score -= createdObstacleFactor;
        }
        /*if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score += avoidedObstacleFactor;
        }*/
        return score;
    }


}
