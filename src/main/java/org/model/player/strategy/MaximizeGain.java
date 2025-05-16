package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MaximizeGain implements BotStrategy, HeuristicEvaluation {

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

        int score = switch (move) {
            case ForwardMove _ -> evaluateForwardMove(move, previous, current);
            case BroadsideMove _ -> evaluateBroadsideMove(previous, current);
            case HookMove _ -> evaluateHookMove(previous, current);
            case LayMinesMove _ -> evaluateLayMinesMove(move, previous);
            case ManeuverMove _ -> evaluateManeuverMove(previous, current);
            case RamMove _ -> evaluateRamMove(previous, current);
            case SteerMove _ -> evaluateSteerMove(previous, current);
            default -> throw new IllegalStateException("Unexpected value: " + move);
        };
        return score;
    }

    @Override
    public List<Move> layMinesFilter(List<Move> all, MatchSimulation simulation)
    {
        //TODO: bot hat mine auf B gelegt während er auf F ist!
        int leftBound = simulation.getCurrentPlayerPosition().lane() - laneBoundsLayMines;
        int rightBound = simulation.getCurrentPlayerPosition().lane() + laneBoundsLayMines;
        List<Move> shortenedLayMinesMoves = new ArrayList<>();
        for (Move move : all) {
            for (Coordinate target : ((LayMinesMove) move).getTargets())
            {
                if(target.lane() >= leftBound && target.lane() <= rightBound) {
                    shortenedLayMinesMoves.add(move);
                    break;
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
        if (avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 4))
        {
            score += avoidedObstacleFactor;
        } else if (movedInfrontOfObstacle(previousPosition, currentPosition, current.getBoard(), 4))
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
            int costofCard = 2 * progressFactor;
            score *= costofCard;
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

    private int evaluateManeuverMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if (progressDelta == 0)
        {
            if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 4))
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
            if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 2))
            {
                score += avoidedObstacleFactor;
            }
            else
            {
                int costOfCard = progressFactor;
                score -= costOfCard;
            }
        }
        return score;
    }

    private int evaluateSteerMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int costOfCard = 0;
        if(progressDelta == 0) {
            costOfCard = progressFactor;
        }
        int score = (progressDelta * progressFactor) - cardPlayedFactor - costOfCard;
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score += avoidedObstacleFactor;
        }
        return score;
    }


}
