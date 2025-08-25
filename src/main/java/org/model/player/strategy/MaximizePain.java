package org.model.player.strategy;

import org.controller.IncompleteMove;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.Board;
import org.model.cards.LayMines;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;
import org.model.player.strategy.moveTree.MoveTreeBuilder;
import org.util.UnderConstruction;

import java.util.*;

import static org.model.player.strategy.HeuristicEvaluation.*;

public class MaximizePain implements BotStrategy
{

    // influences on score
    final int distanceFactor = 3;

    // influences score based on dealt damage
    final int damageFactor = 5;

    // positive influences on score
    final int createdObstacleFactor = 3;

    // restricts the number of lay mines moves that are being evaluated
    final int layMinesAmount = 5;


    @Override
    public List<IncompleteMove> findOptimalMoveSequence(Match match)
    {
        MatchSimulation matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder()
            .build(matchSimulation, this);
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

        int score;
        switch (move)
        {
            case ForwardMove _->
            {
                int possibleProgressGain = ((ForwardMove) move).getDirections().length;
                int costOfCard = possibleProgressGain * distanceFactor;
                score = evaluateMovement(previous, current, costOfCard);
            }
            case ManeuverMove _ ->
            {
                int costOfCard = 2 * distanceFactor;
                score = evaluateMovement(previous, current, costOfCard);
            }
            case SteerMove _ ->   score = evaluateMovement(previous, current, distanceFactor);
            case BroadsideMove _ -> score = evaluateBroadsideMove(move, previous, current);
            case HookMove _ -> score = evaluateHookMove(move, previous, current);
            case LayMinesMove _ -> score = evaluateLayMinesMove(move, previous, current);
            case RamMove _ -> score = evaluateRamMove(move, previous, current);
			case CheatSkipToFinishLine _ ->
				throw new UnderConstruction("Cannot evaluate cheat move for now.");
        }
        score += progressChangeOfCurrentlyWinningPlayer(previous, current);
        //score += evaluateEndPosition(previous, current);
        return score;
    }
/*
    @Override
    public List<IncompleteMove> layMinesFilter(List<IncompleteMove> all, MatchSimulation simulation)
    {
        Collections.shuffle(all);
        List<IncompleteMove> movesToBeRemoved = new ArrayList<>();
        List<IncompleteMove> oneHits = new ArrayList<>();
        Optional<IncompleteMove> doubleHit = Optional.empty();
        int counter = 0;
        for (IncompleteMove move : all)
        {
            if(move.chosenCard().isPresent() && move.chosenCard().get() instanceof LayMines)
            {
                int enemyCount = countShipsOnCoordinates(move.targets(), simulation.getBoard());
                movesToBeRemoved.add(move);
                if(enemyCount == 2)
                {
                    doubleHit = Optional.of(move);
                }
                else if (enemyCount == 1 && counter < layMinesAmount)
                {
                    oneHits.add(move);
                    counter++;
                }
            }
        }

        if(doubleHit.isPresent())
        {
            movesToBeRemoved.remove(doubleHit.get());
            return movesToBeRemoved;
        }
        else if(!oneHits.isEmpty())
        {
            movesToBeRemoved.removeAll(oneHits);
        }
        return movesToBeRemoved;
    }

    */
    @Override
    public List<IncompleteMove> layMinesFilter(List<IncompleteMove> all, MatchSimulation simulation)
    {
        Collections.shuffle(all);

        List<IncompleteMove> layMinesMoves = all.stream()
            .filter(m -> m.chosenCard().orElse(null) instanceof LayMines)
            .toList();

        Optional<IncompleteMove> doubleHit = layMinesMoves.stream()
            .filter(m -> countShipsOnCoordinates(m.targets(), simulation.getBoard()) == 2)
            .findFirst();

        if (doubleHit.isPresent())
        {
            return layMinesMoves.stream()
                .filter(m -> m != doubleHit.get())
                .toList();
        }

        List<IncompleteMove> oneHits = layMinesMoves.stream()
            .filter(m -> countShipsOnCoordinates(m.targets(), simulation.getBoard()) == 1)
            .limit(layMinesAmount)
            .toList();

        return layMinesMoves.stream()
            .filter(m -> !oneHits.contains(m))
            .toList();
    }

    private int evaluateBroadsideMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Direction dir = ((BroadsideMove) move).getDirection();
        Coordinate previousEnemyPosition = findShipBasedOnDirection(
                dir,
                previous.getCurrentPlayerPosition(),
                previous.getBoard()
        );
        int costOfCard =  damageFactor * 2;
        if(previousEnemyPosition == null)
        {
            return -cardPlayedFactor - costOfCard;
        }
        int enemyId = previous.getShipID(previousEnemyPosition);
        Coordinate currentEnemyPosition = current.findShip(enemyId);
        int progressDelta = previousEnemyPosition.progress() - currentEnemyPosition.progress();
        if(progressDelta == 0)
        {
            return -cardPlayedFactor - costOfCard;
        }
        return (progressDelta * damageFactor) - cardPlayedFactor;
    }

    private int evaluateHookMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousEnemyPosition = ((HookMove) move).getTarget();
        int enemyId = previous.getShipID(previousEnemyPosition);
        Coordinate currentEnemyPosition = current.findShip(enemyId);

        int progressDelta = previousEnemyPosition.progress() - currentEnemyPosition.progress();
        int costOfCard =  damageFactor * 2;

        if(progressDelta == 0)
        {
            return -cardPlayedFactor - costOfCard;
        }
        return (progressDelta * damageFactor) - cardPlayedFactor;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        HashMap<Integer, Coordinate> previousEnemyPositions
                = enemyPositions(previous.getBoard(), previous.getCurrentPlayer());
        HashMap<Integer, Coordinate> currentEnemyPositions
                = enemyPositions(current.getBoard(), current.getCurrentPlayer());
        int score = -cardPlayedFactor;
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        for (int id : currentEnemyPositions.keySet())
        {
            if (!createdObstacleForEnemy
                    (previousEnemyPositions.get(id), previous.getBoard(), 3)
                    && createdObstacleForEnemy
                    (currentEnemyPositions.get(id), current.getBoard(), 3))
            {
                score += createdObstacleFactor;
            }
        }
        int progressDeltaSum
                = sumProgressDeltaOfAllEnemies(previousEnemyPositions, currentEnemyPositions);
        int targetAmount = targets.length;
        if(progressDeltaSum == 0)
        {
            score -= (damageFactor * targetAmount * 2);
        }
        else
        {
            score += progressDeltaSum * damageFactor;
        }

        return score;
    }

    private int evaluateRamMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        int score = -cardPlayedFactor;

        Coordinate previousEnemyPosition = ((RamMove) move).getTarget();
        int enemyId = previous.getShipID(previousEnemyPosition);
        Coordinate currentEnemyPosition = current.findShip(enemyId);

        int enemyProgressDelta = currentEnemyPosition.progress() - previousEnemyPosition.progress();
        int enemyLaneDelta = currentEnemyPosition.lane() - previousEnemyPosition.lane();

        int costOfCard =  damageFactor;
        int scoreBasedOnProgressDelta = Math.abs(enemyProgressDelta * damageFactor);
        if(enemyProgressDelta == 0)
        {
            if(enemyLaneDelta != 0
                    && createdObstacleForEnemy
                    (currentEnemyPosition, current.getBoard(), 2))
            {
                score += createdObstacleFactor;
            }
            else
            {
                score -= costOfCard;
            }
        }
        else if (enemyProgressDelta > 0)
        {
            score -= scoreBasedOnProgressDelta + costOfCard;
        }
        else
        {
            score += scoreBasedOnProgressDelta;
        }
        return score;
    }

    private int evaluateMovement(MatchSimulation previous, MatchSimulation current, int costOfCard)
    {
        Coordinate previousPosition = previous.getCurrentPlayerPosition();
        Coordinate currentPosition = current.getCurrentPlayerPosition();
        int progressDelta = currentPosition.progress() - previousPosition.progress();

        Coordinate previousMostProgressedPlayer
                = findMostProgressedPlayer(previousPosition, previous.getBoard());
        Coordinate currentMostProgressedPlayer
                = findMostProgressedPlayer(currentPosition, current.getBoard());

        // if bot is in no position to harm others, reward movement towards finish
        if(minimumAmountOfPlayersOnSameProgress(previous))
        {
            return progressDelta * distanceFactor;
        }

        int previousLaneDistance
                =  Math.abs(previousPosition.lane() - previousMostProgressedPlayer.lane());
        int previousProgressDistance
                =  Math.abs(previousPosition.progress() - previousMostProgressedPlayer.progress());
        int currentLaneDistance
                = Math.abs(currentPosition.lane() - currentMostProgressedPlayer.lane());
        int currentProgressDistance
                =  Math.abs(currentPosition.progress() - currentMostProgressedPlayer.progress());

        int previousCoordinateDistance = previousLaneDistance + previousProgressDistance;
        int currentCoordinateDistance = currentLaneDistance + currentProgressDistance;
        int movementDifference = previousCoordinateDistance - currentCoordinateDistance;

        if(playerWasAndIsNextToEnemy(previousCoordinateDistance, currentCoordinateDistance))
        {
            return -cardPlayedFactor;
        }

        if(movementDifference == 0)
        {
            return -cardPlayedFactor - costOfCard;
        }
        else
        {
            return distanceFactor * movementDifference - cardPlayedFactor;
        }
    }

    int progressChangeOfCurrentlyWinningPlayer(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPlayerPosition = previous.getCurrentPlayerPosition();
        Coordinate winnerPositionBefore
                = findMostProgressedPlayer(previousPlayerPosition, previous.getBoard());
        Coordinate currentPlayerPosition = current.getCurrentPlayerPosition();
        Coordinate winnerPositionAfter
                = findMostProgressedPlayer(currentPlayerPosition, current.getBoard());

        int progressDelta = winnerPositionBefore.progress() - winnerPositionAfter.progress();
        if(progressDelta != 0)
        {
            return progressDelta * distanceFactor;
        }
        else
        {
            return 0;
        }
    }

    private boolean minimumAmountOfPlayersOnSameProgress(MatchSimulation previous)
    {
        int minimumAmount = previous.getActivePlayerAmount() - 1;
        int playerProgress = previous.getCurrentPlayerPosition().progress();
        HashMap<Integer, Coordinate> enemyPositions
                = enemyPositions(previous.getBoard(), previous.getCurrentPlayer());
        int actualAmount = 0;
        for (Map.Entry<Integer, Coordinate> coordinate : enemyPositions.entrySet())
        {
            if(coordinate.getValue().progress() == playerProgress)
            {
                actualAmount++;
            }
        }
        return actualAmount >= minimumAmount;
    }

    private boolean playerWasAndIsNextToEnemy(int previousCoordinateDistance,
                                              int currentCoordinateDistance)
    {
        return previousCoordinateDistance
                == currentCoordinateDistance && previousCoordinateDistance <= 2;
    }


    private boolean createdObstacleForEnemy(Coordinate position,
											Board simulation , int obstacleRange)
    {
        return hasObstacleInLane(position.lane(), position.progress(), simulation, obstacleRange);
    }


    private int sumProgressDeltaOfAllEnemies(HashMap<Integer, Coordinate> previousEnemyPositions,
                                             HashMap<Integer, Coordinate> currentEnemyPositions)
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


    private HashMap<Integer, Coordinate> enemyPositions(Board board, int currentPlayerId)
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

    private int countShipsOnCoordinates(Coordinate[] coordinates, Board simulation)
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

    private boolean boardCoordinateIsOccupied(Coordinate coordinate, Board simulation)
    {
        Optional<Entity> entity = Optional.ofNullable(simulation.boardLayout().get(coordinate));
        return entity.isPresent();
    }

    private boolean boardCoordinateHasShip(Coordinate coordinate, Board simulation)
    {
        return simulation.boardLayout().get(coordinate).isShip();
    }

    private Coordinate findShipBasedOnDirection(Direction direction, Coordinate startPosition,
                                                Board simulation)
    {
        Coordinate nextPos = direction.appliedTo(startPosition);
        while(nextPos.lane() <= simulation.maxLane()
                && nextPos.lane() > 0
                && nextPos.progress() <= simulation.maxProgress()
                && nextPos.progress() > 0)
        {
            if (boardCoordinateIsOccupied(nextPos, simulation)
                    && boardCoordinateHasShip(nextPos, simulation))
            {
                return nextPos;
            }
            nextPos = direction.appliedTo(nextPos);
        }
        return null;
    }

    private Coordinate findMostProgressedPlayer(Coordinate ownPosition, Board simulation)
    {
        Coordinate winnerPosition
                = new Coordinate(simulation.maxLane()/2, simulation.maxProgress());
        int currentMax = 0;
        for (Coordinate c : simulation.boardLayout().keySet())
        {
            if (boardCoordinateHasShip(c, simulation)
                    && c != ownPosition && c.progress() > currentMax)
            {
                winnerPosition = c;
                currentMax = c.progress();
            }
        }
        return winnerPosition;
    }


    public int evaluateEndPosition(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate positionBefore = previous.getCurrentPlayerPosition();
        Coordinate positionAfter = current.getCurrentPlayerPosition();
        int score = 0;

        if(!positionBefore.equals(positionAfter))
        {
            score += evaluatePositionBehind(current);
            score += evaluatePositionsInFront(current);
        }

        return score;
    }
}
