package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.Board;
import org.model.cards.LayMines;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.MatchSimulation;
import org.model.moves.*;
import org.util.UnderConstruction;

import java.util.*;
import java.util.stream.Stream;

import static org.model.player.strategy.EvaluationUtils.*;
import static org.model.player.strategy.evaluation_utils.CoordinateUtils.shipAt;
import static org.model.player.strategy.evaluation_utils.MoveUtils.*;
import static org.model.player.strategy.evaluation_utils.PositionUtils.*;


/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie definiert das spielerische Verhalten eines Computergegners. Dahingehend
 * durchlaufen mögliche Spielzüge einen Evaluierungsprozess, nachdem die Eignung des Spielzugs
 * innerhalb dieser Verhaltensstrategie bewertet wird.</p>
 *
 * <p>Diese Variante zielt darauf ab, Entscheidungen zu treffen, um möglichst hohen Schaden bei
 * anderen Spielern anzurichten und diese größtmöglich zu behindern. Bewegungskarten werden
 * in erster Linie dazu eingesetzt die Distanz zu dem Spieler zu minimieren, der aktuell den größten
 * Fortschritt erzielt hat. Diese Strategie versucht also eine Reihe an Zügen mit möglichst
 * hohem Schadenspotenzial auszuspielen. Dabei spielt die eigene Gewinnabsicht nur eine
 * sehr untergeordnete Rolle und es kann häufig dazu kommen, dass diese Strategie bei Verfolgung
 * dieses Ziels den eigenen Fortschritt behindert.</p>
 */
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
    public int evaluateMove(Move move, MatchSimulation preMove, MatchSimulation postMove)
    {
        if(isWinningMove(preMove, postMove))
        {
            return winningScore;
        }
        if(moveIsResponsibleForEnemyWin(preMove, postMove))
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
                score = evaluateMovement(preMove, postMove, costOfCard);
            }
            case ManeuverMove _ ->
            {
                int costOfCard = 2 * distanceFactor;
                score = evaluateMovement(preMove, postMove, costOfCard);
            }
            case SteerMove _ ->   score = evaluateMovement(preMove, postMove, distanceFactor);
            case BroadsideMove _ -> score = evaluateBroadsideMove(move, preMove, postMove);
            case HookMove _ -> score = evaluateHookMove(move, preMove, postMove);
            case LayMinesMove _ -> score = evaluateLayMinesMove(move, preMove, postMove);
            case RamMove _ -> score = evaluateRamMove(move, preMove, postMove);
			case CheatSkipToFinishLine _ ->
				throw new UnderConstruction("Cannot evaluate cheat move for now.");
        }
        score += progressChangeOfCurrentlyWinningPlayer(preMove, postMove);
        return score;
    }

    @Override
    public List<IncompleteMove> pruneMoves(
        List<IncompleteMove> candidates,
        MatchSimulation simulatedState
    )
    {
        // shuffle to remove deterministic selection of kept moves
        List<IncompleteMove> shuffled = new ArrayList<>(candidates);
        Collections.shuffle(shuffled);

        // keep all non laymines moves
        List<IncompleteMove> nonLayMines = shuffled.stream()
            .filter(m -> !(m.chosenCard().orElse(null) instanceof LayMines))
            .toList();

        // filter laymines moves
        List<IncompleteMove> layMinesMoves = shuffled.stream()
            .filter(m -> m.chosenCard().orElse(null) instanceof LayMines)
            .toList();

        Optional<IncompleteMove> doubleHit = layMinesMoves.stream()
            .filter(m ->
                countShipsOnCoordinates(m.targets(), simulatedState.getBoard()) == 2
            )
            .findFirst();

        List<IncompleteMove> keptLayMines;

        // pruning rule: focus double hit or get all single hits
		keptLayMines = doubleHit.map(List::of).orElseGet(() -> layMinesMoves.stream()
			.filter(m ->
				countShipsOnCoordinates(m.targets(), simulatedState.getBoard()) == 1
			)
			.limit(layMinesAmount)
			.toList());

        return Stream.concat(nonLayMines.stream(), keptLayMines.stream())
            .toList();
    }

    private int evaluateBroadsideMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Coordinate[] broadSideTarget = targetsOf(move, previous);
        int costOfCard =  damageFactor * 2;
        if(!shipAt(previous, broadSideTarget[0]))
        {
            return -cardPlayedFactor - costOfCard;
        }
        int enemyShipID = previous.getShipID(broadSideTarget[0]);
        Coordinate currentPositionOfEnemyShip = current.findShip(enemyShipID);
        int progressDiff = -progressDifference(broadSideTarget[0], currentPositionOfEnemyShip);
        if(progressDiff == 0)
        {
            return -cardPlayedFactor - costOfCard;
        }
        return (progressDiff * damageFactor) - cardPlayedFactor;
    }

    private int evaluateHookMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousEnemyPosition = targetsOf(move, previous)[0];
        int enemyId = previous.getShipID(previousEnemyPosition);
        Coordinate currentEnemyPosition = current.findShip(enemyId);

        int progressDelta = -progressDifference(previousEnemyPosition, currentEnemyPosition);
        int costOfCard =  damageFactor * 2;

        if(progressDelta == 0)
        {
            return -cardPlayedFactor - costOfCard;
        }
        return (progressDelta * damageFactor) - cardPlayedFactor;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        Map<Integer, Coordinate> preMoveEnemyPositions
            = playerPositions(List.of(previous.getCurrentPlayer()), previous);
        Map<Integer, Coordinate> postMoveEnemyPositions
            = playerPositions(List.of(previous.getCurrentPlayer()), current);
        int score = -cardPlayedFactor;
        Coordinate[] targets = targetsOf(move, previous);
        for (int id : postMoveEnemyPositions.keySet())
        {
            if (!createdObstacleForEnemy
                    (preMoveEnemyPositions.get(id), previous, 3)
                    && createdObstacleForEnemy
                    (postMoveEnemyPositions.get(id), current, 3))
            {
                score += createdObstacleFactor;
            }
        }
        int progressDeltaSum
                = sumProgressDeltaOfAllEnemies(preMoveEnemyPositions, postMoveEnemyPositions);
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

        Coordinate previousEnemyPosition = targetsOf(move, previous)[0];
        int enemyId = previous.getShipID(previousEnemyPosition);
        Coordinate currentEnemyPosition = current.findShip(enemyId);

        int enemyProgressDelta = progressDifference(previousEnemyPosition, currentEnemyPosition);
        int enemyLaneDelta = laneDifference(previousEnemyPosition, currentEnemyPosition);

        int costOfCard =  damageFactor;
        int scoreBasedOnProgressDelta = Math.abs(enemyProgressDelta * damageFactor);
        if(enemyProgressDelta == 0)
        {
            if(enemyLaneDelta != 0
                    && createdObstacleForEnemy
                    (currentEnemyPosition, current, 2))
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
        Coordinate previousPosition = previous.currentPlayerPosition();
        Coordinate currentPosition = current.currentPlayerPosition();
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
        Coordinate previousPlayerPosition = previous.currentPlayerPosition();
        Coordinate winnerPositionBefore
                = findMostProgressedPlayer(previousPlayerPosition, previous.getBoard());
        Coordinate currentPlayerPosition = current.currentPlayerPosition();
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
        int playerProgress = previous.currentPlayerPosition().progress();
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
											MatchSimulation simulation , int obstacleRange)
    {
        return hasObstacleInLane(position, simulation, obstacleRange);
    }


    private int sumProgressDeltaOfAllEnemies(Map<Integer, Coordinate> previousEnemyPositions,
                                             Map<Integer, Coordinate> currentEnemyPositions)
    {
        int delta = 0;
        for (int id : currentEnemyPositions.keySet())
        {
			delta += progressDifference(currentEnemyPositions.get(id),
				previousEnemyPositions.get(id));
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
}
