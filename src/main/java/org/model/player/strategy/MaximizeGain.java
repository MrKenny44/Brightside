package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.List;

public class MaximizeGain implements BotStrategy {

    MoveTree moveTree;

    private final int progressFactor = 5;
    private final int cardPlayedFactor = -1;
    private final int enemyHitFactor = 2;
    private final int avoidedObstacleFactor = 3;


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
                break;
            case HookMove _:
                break;
            case LayMinesMove _:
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
        return progressDelta * progressFactor + cardPlayedFactor - costofCard;
    }

    private int evaluateBroadsideMove(Move move, MatchSimulation previous, MatchSimulation current)
    {

        return 0;
    }

    private boolean hasObstacleInLane(int lane) {
        return false;
    }



}
