package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.MoveResolver;
import org.model.cards.Card;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.List;

public class MaximizeGain implements BotStrategy {

    MoveTree moveTree;

    private final int cardPlayedFactor = 1;

    private final int progressFactor = 5;
    private final int enemyHitFactor = 2;
    private final int avoidedObstacleFactor = 3;

    private final int obstacleRange = 4;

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
        int score = 0;
        switch (move)
        {
            case ForwardMove _:
                score = evaluateForwardMove(move, previous, current);
                break;
            case BroadsideMove _:
                score = evaluateBroadsideMove(previous, current);
                break;
            case HookMove _:
                score = evaluateHookMove(previous, current);
                break;
            case LayMinesMove _:
                score = evaluateLayMinesMove(move, previous, current);
                break;
            case ManeuverMove _:
                break;
            case RamMove _:
                break;
            case SteerMove _:
                break;
          default:
            throw new IllegalStateException("Unexpected value: " + move);
        }
        System.out.println("Score: " + score);
        return score;
    }

    private int evaluateForwardMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        int progressDelta = currentPosition.progress() - previousPosition.progress();
        int costofCard = 0;
        if(progressDelta <= 0)
        {
            costofCard = ((ForwardMove) move).getDirections().length * progressFactor;
            System.out.println("Cost:" + costofCard);
        }
        System.out.println("Progress:" + progressDelta);
        System.out.println("Previous:" + previousPosition);
        System.out.println("Current: " + currentPosition);
        return progressDelta * progressFactor - cardPlayedFactor - costofCard;
    }

    private int evaluateBroadsideMove(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        if (avoidedObstacle(previousPosition, currentPosition, current.getBoard())) {
            return avoidedObstacleFactor - cardPlayedFactor;
        }
        return -cardPlayedFactor;
    }

    private boolean avoidedObstacle(Coordinate previousPosition, Coordinate currentPosition, MoveResolver simulationBoard)
    {
        return hasObstacleInLane(previousPosition.lane(), previousPosition.progress(), simulationBoard)
                && !hasObstacleInLane(currentPosition.lane(), currentPosition.progress(), simulationBoard);
    }

    private boolean hasObstacleInLane(int playerLane, int playerProgress, MoveResolver simulation)
    {
        for (Coordinate obstacle : simulation.boardLayout().keySet())
        {
            if (obstacle.lane() == playerLane
                    && obstacle.progress() > playerProgress
                    && obstacle.progress() <= (playerProgress + obstacleRange)) {
                return true;
            }
        }
        return false;
    }

    private int evaluateHookMove(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().getCurrentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().getCurrentPlayerPosition();
        int progressDelta = currentPosition.progress() - previousPosition.progress();
        int costofCard = 0;
        if(progressDelta <= 0) {
            costofCard = 2 * progressFactor;
        }
        System.out.println("Progress:" + progressDelta);
        System.out.println("Previous:" + previousPosition);
        System.out.println("Current: " + currentPosition);
        return progressDelta * progressFactor - cardPlayedFactor - costofCard;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        if(entityIsHit(targets,previous)){
            return avoidedObstacleFactor - cardPlayedFactor;
        }
        //TODO: implement created Obstacle on own lane without player infront of player

        return -cardPlayedFactor;// - createdObstacleFactor;
    }

    private boolean entityIsHit(Coordinate[] coordinates, MatchSimulation previous)
    {
        for (Coordinate coordinate : coordinates) {
            if (previous.getBoard().boardLayout().get(coordinate) != null) {
                return true;
            }
        }
        return false;
    }


}
