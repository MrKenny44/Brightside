package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.ArrayList;
import java.util.List;

public class MaximizeGain implements BotStrategy {

    private MoveTree moveTree;

    // negative influences on score
    public final int cardPlayedFactor = 1;
    private final int createdObstacleFactor = 5;

    // influences score based on gained progress
    private final int progressFactor = 5;

    // positive influences on score
    private final int avoidedObstacleFactor = 3;
    private final int mineHitFactor = 2;


    @Override
    public List<Move> findOptimalMoveSequence(Match match)
    {
        MatchSimulation matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match);
        this.moveTree = new MoveTree(matchSimulation, this);
        System.out.println(moveTree.findSmartestMoves());
        return moveTree.findSmartestMoves();
    }

    @Override
    public int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        if(isWinningMove(previous, current))
        {
            return BotStrategy.winningScore;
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
        //System.out.println("Score: " + score);
        return score;
    }

    @Override
    public List<Move> layMinesFilter(List<Move> all, MatchSimulation simulation)
    {
        List<Move> shortenedLayMinesMoves = new ArrayList<>();
        for (Move move : all) {
            for (Coordinate target : ((LayMinesMove) move).getTargets())
            {
                if(target.lane() == simulation.getCurrentPlayerPosition().lane()) {
                    shortenedLayMinesMoves.add(move);
                    break;
                }
            }
        }
        return shortenedLayMinesMoves;
    }

    private boolean isWinningMove(MatchSimulation previous, MatchSimulation current)
    {
        return previous.getCurrentPlayer() != current.getCurrentPlayer();
    }

    private int evaluateForwardMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        //System.out.println("PreCostofCard" + score);
        //System.out.println("ProgressDelta" + progressDelta);
        //System.out.println("ProgressDelta * factor" + (progressDelta * progressFactor));
        //System.out.println("-1 " + -cardPlayedFactor);
        if(progressDelta <= 0)
        {
            int costOfCard = ((ForwardMove) move).getDirections().length * progressFactor;
            score -= costOfCard;
        }
        //System.out.println("Progress:" + progressDelta);
        //System.out.println("Previous:" + previous.getSimulation().getCurrentPlayerPosition());
        //System.out.println("Current: " + current.getSimulation().getCurrentPlayerPosition());
        return score;
    }

    private int calculateProgressDelta(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        //System.out.println(currentPosition.progress() +"-"+ previousPosition.progress());
        return currentPosition.progress() - previousPosition.progress();

    }

    private int evaluateBroadsideMove(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        int progressDelta = calculateProgressDelta(previous, current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if (avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 4))
        {
            score += avoidedObstacleFactor;
        }
        return score;
    }

    private boolean avoidedObstacle(Coordinate previousPosition, Coordinate currentPosition, MoveResolver simulationBoard, int obstacleRange)
    {
        return hasObstacleInLane(previousPosition.lane(), previousPosition.progress(), simulationBoard, obstacleRange)
                && !hasObstacleInLane(currentPosition.lane(), currentPosition.progress(), simulationBoard, obstacleRange);
    }

    private boolean hasObstacleInLane(int playerLane, int playerProgress, MoveResolver simulation, int obstacleRange)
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

    private int evaluateHookMove(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        int progressDelta = calculateProgressDelta(previous,current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if(progressDelta <= 0)
        {
            int costofCard = 2 * progressFactor;
            score *= costofCard;
        }
        //System.out.println("Progress:" + progressDelta);
        //System.out.println("Previous:" + previousPosition);
        //System.out.println("Current: " + currentPosition);
        return score;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous)
    {
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        int score = -cardPlayedFactor;
        if(entityHitOnSameLane(targets,previous))
        {
            score += mineHitFactor;
        } else
        {
            score -= createdObstacleFactor;
        }
        return score;
    }

    private boolean entityHitOnSameLane(Coordinate[] targets, MatchSimulation previous)
    {
        for (Coordinate coordinate : targets)
        {
            if (previous.getBoard().boardLayout().get(coordinate) != null)
            {
                return true;
            }
        }
        return false;
    }

    private int evaluateManeuverMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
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
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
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
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score += avoidedObstacleFactor;
        }
        return score;
    }


}
