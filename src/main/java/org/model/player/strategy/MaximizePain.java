package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.HashMap;
import java.util.List;

public class MaximizePain implements BotStrategy {

    // negative influences on score
    public final int cardPlayedFactor = 1;
    private final int createdObstacleFactor = 5;

    // influences score based on dealt damage
    private final int damageFactor = 5;

    // positive influences on score
    private final int avoidedObstacleFactor = 3;
    private final int mineHitFactor = 2;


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
            return BotStrategy.winningScore;
        }

        int score = switch (move) {/*
            case ForwardMove _ -> evaluateForwardMove(move, previous, current);*/

            case BroadsideMove _ -> evaluateBroadsideMove(previous, current);
            case HookMove _ -> evaluateHookMove(previous, current);
            /*
            case LayMinesMove _ -> evaluateLayMinesMove(move, previous);
            case ManeuverMove _ -> evaluateManeuverMove(previous, current);
            case RamMove _ -> evaluateRamMove(previous, current);
            case SteerMove _ -> evaluateSteerMove(previous, current);
            */
            default -> throw new IllegalStateException("Unexpected value: " + move);
        };
        return score;
    }

    private int evaluateBroadsideMove(MatchSimulation previous, MatchSimulation current)
    {
        HashMap<Integer, Coordinate> previousEnemyPositions = enemyPositions(previous.getBoard(), previous.getCurrentPlayer());
        HashMap<Integer, Coordinate> currentEnemyPositions = enemyPositions(current.getBoard(), current.getCurrentPlayer());
        int progressDeltaSum = sumProgressDeltaOfAllEnemies(previousEnemyPositions, currentEnemyPositions);
        int costOfCard =  damageFactor * 2;
        if(previousEnemyPositions.equals(currentEnemyPositions))
            return -cardPlayedFactor - costOfCard;
        return (progressDeltaSum * damageFactor) - cardPlayedFactor;
    }

    private int evaluateHookMove(MatchSimulation previous, MatchSimulation current)
    {
        HashMap<Integer, Coordinate> previousEnemyPositions = enemyPositions(previous.getBoard(), previous.getCurrentPlayer());
        HashMap<Integer, Coordinate> currentEnemyPositions = enemyPositions(current.getBoard(), current.getCurrentPlayer());
        int progressDeltaSum = sumProgressDeltaOfAllEnemies(previousEnemyPositions, currentEnemyPositions);
        int costOfCard =  damageFactor * 2;
        if(previousEnemyPositions.equals(currentEnemyPositions))
            return -cardPlayedFactor - costOfCard;
        return (progressDeltaSum * damageFactor) - cardPlayedFactor;
    }

    private int sumProgressDeltaOfAllEnemies(HashMap<Integer, Coordinate> previousEnemyPositions, HashMap<Integer, Coordinate> currentEnemyPositions)
    {
        int delta = 0;
        for (int id : currentEnemyPositions.keySet())
        {
            Coordinate currentPos = currentEnemyPositions.get(id);
            Coordinate previousPos = previousEnemyPositions.get(id);
            if(currentPos.progress() != previousPos.progress())
            {
                delta += (previousPos.progress() - currentPos.progress());
            }
        }
        return delta;
    }

    private HashMap<Integer, Coordinate> enemyPositions(MoveResolver board, int currentPlayerId)
    {
        HashMap<Integer, Coordinate> playerPositions = new HashMap<>();
        for (Coordinate c :  board.boardLayout().keySet())
        {
            if(board.boardLayout().get(c).isShip())
            {
                int shipID = ((Ship) board.boardLayout().get(c)).playerID();
                if(shipID != currentPlayerId)
                {
                    playerPositions.put(shipID, c);
                }
            }
        }
        return playerPositions;
    }

    @Override
    public List<Move> layMinesFilter(List<Move> all, MatchSimulation simulation) {
        return BotStrategy.super.layMinesFilter(all, simulation);
    }

    private boolean isWinningMove(MatchSimulation previous, MatchSimulation current)
    {
        return previous.getCurrentPlayer() != current.getCurrentPlayer();
    }
}
