package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.List;

public class MaximizeGain implements BotStrategy {

    MoveTree moveTree;

    // negative influences
    public final int cardPlayedFactor = 1;
    private final int createdObstacleFactor = 5;

    // positive influences
    private final int progressFactor = 5;
    private final int avoidedObstacleFactor = 3;
    private final int mineHitFactor = 2;


    @Override
    public List<Move> findOptimalMoveSequence(Match match)
    {
        MatchSimulation matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match);
        moveTree = new MoveTree(matchSimulation, this);


        return List.of();
    }

    @Override
    public int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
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
        System.out.println("Score: " + score);
        return score;
    }

    private int evaluateForwardMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int costofCard = 0;
        if(progressDelta <= 0)
        {
            costofCard = ((ForwardMove) move).getDirections().length * progressFactor;
            System.out.println("Cost:" + costofCard);
        }
        System.out.println("Progress:" + progressDelta);
        System.out.println("Previous:" + previous.getSimulation().getCurrentPlayerPosition());
        System.out.println("Current: " + current.getSimulation().getCurrentPlayerPosition());
        return progressDelta * progressFactor - cardPlayedFactor - costofCard;
    }

    private int calculateProgressDelta(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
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
        int costofCard = 0;
        if(progressDelta <= 0)
        {
            costofCard = 2 * progressFactor;
        }
        System.out.println("Progress:" + progressDelta);
        System.out.println("Previous:" + previousPosition);
        System.out.println("Current: " + currentPosition);
        return progressDelta * progressFactor - cardPlayedFactor - costofCard;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous)
    {
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        int score = -cardPlayedFactor;
        if(entityHitOnSameLane(targets,previous))
        {
            score += mineHitFactor;
        } else if (placedMineOnSameLaneNoEntity(targets, previous))
        {
            score -= createdObstacleFactor;
        }
        return score;
    }

    private boolean entityHitOnSameLane(Coordinate[] coordinates, MatchSimulation previous)
    {
        Coordinate position = previous.getCurrentPlayerPosition();
        for (Coordinate coordinate : coordinates)
        {
            if (previous.getBoard().boardLayout().get(coordinate) != null
                    && position.lane() == coordinate.lane())
            {
                return true;
            }
        }
        return false;
    }

    private boolean placedMineOnSameLaneNoEntity(Coordinate[] coordinates, MatchSimulation previous)
    {
        Coordinate position = previous.getCurrentPlayerPosition();
        for (Coordinate coordinate : coordinates)
        {
            if (previous.getBoard().boardLayout().get(coordinate) == null
                    && position.lane() == coordinate.lane())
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
        int score = progressDelta * progressFactor - cardPlayedFactor;
        if (progressDelta == 0
                && avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 4))
        {
            score += avoidedObstacleFactor;
        }
        return score;
    }

    private int evaluateRamMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        int score = progressDelta * progressFactor - cardPlayedFactor;
        if (progressDelta == 0
                && avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 2))
        {
            score += avoidedObstacleFactor;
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
        int score = progressDelta * progressFactor - cardPlayedFactor - costOfCard;
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        if(avoidedObstacle(previousPosition, currentPosition, current.getBoard(), 1))
        {
            score += avoidedObstacleFactor;
        }
        return score;
    }


}
