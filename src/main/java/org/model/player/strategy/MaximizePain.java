package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.MoveResolver;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.*;

public class MaximizePain implements BotStrategy, HeuristicEvaluation {

    // negative influences on score
    //private final int createdObstacleFactor = 5;
    private final int distanceFactor = 3;

    // influences score based on dealt damage
    public final int damageFactor = 5;

    // positive influences on score
    private final int createdObstacleFactor = 3;

    // restricts amount of lay mines moves that are being evaluated
    public final int layMinesAmount = 5;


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

        int score = switch (move) {
            case ForwardMove _-> evaluateForwardMove(move, previous, current);
            case ManeuverMove _, SteerMove _ -> evaluateMovement(previous, current);

            case BroadsideMove _ -> evaluateBroadsideMove(move, previous, current);
            case HookMove _ -> evaluateHookMove(move, previous, current);
            case LayMinesMove _ -> evaluateLayMinesMove(move, previous, current);
            case RamMove _ -> evaluateRamMove(move, previous, current);
            default -> throw new IllegalStateException("Unexpected value: " + move);
        };
        return score;
    }

    private int evaluateBroadsideMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Direction dir = ((BroadsideMove) move).getDirection();
        Coordinate previousEnemyPosition = findShipBasedOnDirection(dir, previous.getCurrentPlayerPosition(), previous.getBoard());
        int costOfCard =  damageFactor * 2;
        if(previousEnemyPosition == null)
        { return -cardPlayedFactor - costOfCard; }
        int enemyId = ((Ship) previous.getBoard().boardLayout().get(previousEnemyPosition)).playerID();
        Coordinate currentEnemyPosition = current.getBoard().findShip(enemyId).e1();
        int progressDelta = previousEnemyPosition.progress() - currentEnemyPosition.progress();
        if(progressDelta == 0)
        { return -cardPlayedFactor - costOfCard; }
        return (progressDelta * damageFactor) - cardPlayedFactor;
    }

    private int evaluateHookMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousEnemyPosition = ((HookMove) move).getTarget();
        int enemyId = ((Ship)previous.getBoard().boardLayout().get(previousEnemyPosition)).playerID();
        Coordinate currentEnemyPosition = current.getBoard().findShip(enemyId).e1();

        int progressDelta = previousEnemyPosition.progress() - currentEnemyPosition.progress();
        int costOfCard =  damageFactor * 2;

        if(progressDelta == 0)
        { return -cardPlayedFactor - costOfCard; }
        return (progressDelta * damageFactor) - cardPlayedFactor;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        HashMap<Integer, Coordinate> previousEnemyPositions = enemyPositions(previous.getBoard(), previous.getCurrentPlayer());
        HashMap<Integer, Coordinate> currentEnemyPositions = enemyPositions(current.getBoard(), current.getCurrentPlayer());
        int score = -cardPlayedFactor;
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        for (int id : currentEnemyPositions.keySet())
        {
            if (!createdObstacleForEnemy(previousEnemyPositions.get(id), previous.getBoard(), 3)
                    && createdObstacleForEnemy(currentEnemyPositions.get(id), current.getBoard(), 3))
            {
                score += createdObstacleFactor;
            }
        }
        int progressDeltaSum = sumProgressDeltaOfAllEnemies(previousEnemyPositions, currentEnemyPositions);
        int targetAmount = targets.length;
        if(progressDeltaSum == 0)
        { score -= (damageFactor * targetAmount * 2); }
        else
        { score += progressDeltaSum * damageFactor; }

        return score;
    }

    private int evaluateRamMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        //TODO: ramming enemy but enemy doesnt change progress
        //TODO: if enemy is winning, enemyId is not present anymore
        Coordinate previousEnemyPosition = ((RamMove) move).getTarget();
        int enemyId = ((Ship)previous.getBoard().boardLayout().get(previousEnemyPosition)).playerID();
        Coordinate currentEnemyPosition = current.getBoard().findShip(enemyId).e1();

        int progressDelta = currentEnemyPosition.progress() - previousEnemyPosition.progress();
        int costOfCard =  damageFactor;
        int score = -cardPlayedFactor;
        int progressDamage = Math.abs(progressDelta * damageFactor);
        if(progressDelta == 0)
        {
            if(createdObstacleForEnemy(currentEnemyPosition, current.getBoard(), 2))
                { score += createdObstacleFactor; }
            else
                { score -= costOfCard; }
        }
        else if (progressDelta > 0)
            { score -= progressDamage + costOfCard; }
        else
            { score += progressDamage; }
        return score;
    }

    private int evaluateForwardMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        //TODO: lane distance for maneuver and steer
        Coordinate previousPosition = previous.getCurrentPlayerPosition();
        Coordinate currentPosition = current.getCurrentPlayerPosition();
        Coordinate previousMostProgressedPlayer = findMostProgressedPlayer(previousPosition, previous.getBoard());
        Coordinate currentMostProgressedPlayer = findMostProgressedPlayer(currentPosition, current.getBoard());

        int currentProgressDistance = currentPosition.progress() - currentMostProgressedPlayer.progress();
        int previousProgressDistance = previousPosition.progress() - previousMostProgressedPlayer.progress();
        int progressDistanceDelta = currentProgressDistance - previousProgressDistance;
        int possibleProgressGain = ((ForwardMove) move).getDirections().length;
        if (progressDistanceDelta == 0)
        {
            int costOfCard = distanceFactor * possibleProgressGain;
            return -cardPlayedFactor - costOfCard;
        }
        else if(currentProgressDistance > 1)
        {
            return -cardPlayedFactor - distanceFactor * progressDistanceDelta;
        }
        else
        {
            return distanceFactor * progressDistanceDelta - cardPlayedFactor;
        }
    }

    private int evaluateMovement(MatchSimulation previous, MatchSimulation current)
    {
        //TODO: lane distance for maneuver and steer
        Coordinate previousPosition = previous.getCurrentPlayerPosition();
        Coordinate currentPosition = current.getCurrentPlayerPosition();
        Coordinate previousMostProgressedPlayer = findMostProgressedPlayer(previousPosition, previous.getBoard());
        Coordinate currentMostProgressedPlayer = findMostProgressedPlayer(currentPosition, current.getBoard());

        int currentProgressDistance = currentPosition.progress() - currentMostProgressedPlayer.progress();
        int previousProgressDistance = previousPosition.progress() - previousMostProgressedPlayer.progress();
        int progressDistanceDelta = currentProgressDistance - previousProgressDistance;
        if (progressDistanceDelta == 0)
        {
            int costOfCard = distanceFactor;
            return -cardPlayedFactor - costOfCard;
        }
        else if(currentProgressDistance > 1)
        {
            return -cardPlayedFactor - distanceFactor * progressDistanceDelta;
        }
        else
        {
            return distanceFactor * progressDistanceDelta - cardPlayedFactor;
        }
    }




    private boolean createdObstacleForEnemy(Coordinate position, MoveResolver simulation , int obstacleRange)
    {
        return hasObstacleInLane(position.lane(), position.progress(), simulation, obstacleRange);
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
            if(boardCoordinateHasShip(c,board))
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
        Collections.shuffle(all);
        List<Move> filtered = new ArrayList<>();
        for (Move move : all)
        {
            Coordinate[] targets = ((LayMinesMove) move).getTargets();
            int enemyCount = countShipsOnCoordinates(targets, simulation.getBoard());
            if(enemyCount == targets.length)
            {
                List<Move> perfectMove = new ArrayList<>();
                perfectMove.add(move);
                return perfectMove;
            }
            else if (enemyCount > 0 && filtered.size() <= layMinesAmount)
                { filtered.add(move); }
        }
        return filtered;
    }

    private int countShipsOnCoordinates(Coordinate[] coordinates, MoveResolver simulation)
    {
        int count = 0;
        for (Coordinate coordinate : coordinates)
        {
            if (boardCoordinateIsOccupied(coordinate, simulation)
                    && boardCoordinateHasShip(coordinate, simulation))
            {
                count++;
            }
        }
        return count;
    }

    private boolean boardCoordinateIsOccupied(Coordinate coordinate, MoveResolver simulation)
    {
        Optional<Entity> entity = Optional.ofNullable(simulation.boardLayout().get(coordinate));
        return entity.isPresent();
    }

    private boolean boardCoordinateHasShip(Coordinate coordinate, MoveResolver simulation)
    {
        return simulation.boardLayout().get(coordinate).isShip();
    }

    private Coordinate findShipBasedOnDirection(Direction direction, Coordinate startPosition, MoveResolver simulation)
    {
        Coordinate nextPos = direction.appliedTo(startPosition);
        while(nextPos.lane() <= simulation.maxLane()
                && nextPos.lane() > 0
                && nextPos.progress() <= simulation.maxProgress()
                && nextPos.progress() > 0)
        {
            if (boardCoordinateIsOccupied(nextPos, simulation) && boardCoordinateHasShip(nextPos, simulation))
            {
                return nextPos;
            }
            nextPos = direction.appliedTo(nextPos);
        }
        return null;
    }

    private Coordinate findMostProgressedPlayer(Coordinate ownPosition, MoveResolver simulation)
    {
        Coordinate winnerPosition = null;
        int currentMax = 0;
        for (Coordinate c : simulation.boardLayout().keySet())
        {
            if (boardCoordinateHasShip(c, simulation) && c != ownPosition && c.progress() > currentMax)
            {
                winnerPosition = c;
                currentMax = c.progress();
            }
        }
        return winnerPosition;
    }

}
