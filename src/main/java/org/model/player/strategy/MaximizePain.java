package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.cards.LayMines;
import org.model.match.MatchSimulation;
import org.model.moves.*;

import java.util.*;
import java.util.stream.Stream;

import static org.model.player.strategy.evaluation_utils.CoordinateUtils.*;
import static org.model.player.strategy.evaluation_utils.MoveUtils.*;
import static org.model.player.strategy.evaluation_utils.PositionUtils.*;

public class MaximizePain implements BotStrategy
{
    // influences on score
    static final int DISTANCE_FACTOR = 3;
    static final int DAMAGE_FACTOR = 5;

    // positive influences on score
    private static final int CREATED_OBSTACLE = 3;

    // restricts the number of lay mines moves that are being evaluated
    private static final int LAY_MINES_AMOUNT = 5;

    @Override
    public Score evaluateMove(Move move, MatchSimulation preMove, MatchSimulation postMove)
    {
        if (isWinningMove(preMove, postMove))
        {
            return Score.win();
        }
        if (moveIsResponsibleForEnemyWin(preMove, postMove))
        {
            return Score.loss();
        }

        Score score = switch (move)
        {
            case ForwardMove _ ->
            {
                int progressGain = ((ForwardMove) move).getDirections().length;
                yield evaluateMovement(preMove, postMove, progressGain * DISTANCE_FACTOR);
            }
            case ManeuverMove _ ->
                evaluateMovement(preMove, postMove, 2 * DISTANCE_FACTOR);

            case SteerMove _ ->
                evaluateMovement(preMove, postMove, DISTANCE_FACTOR);

            case BroadsideMove _, HookMove _ ->
                evaluateDirectDamageMove(
                    targetsOf(move, preMove)[0],
                    preMove,
                    postMove,
                    2 * DAMAGE_FACTOR
                );

            case LayMinesMove _ ->
                evaluateLayMinesMove(move, preMove, postMove);

            case RamMove _ ->
                evaluateRamMove(move, preMove, postMove);

            case CheatSkipToFinishLine _ ->
                Score.win();
        };

        score.decrement(); // card played factor
        //reward harming most progressed player
        score.add(evaluateProgressOfMostProgressedPlayer(preMove, postMove));
        return score;
    }

    @Override
    public List<IncompleteMove> pruneMoves(
        List<IncompleteMove> candidates,
        MatchSimulation simulatedState)
    {
        List<IncompleteMove> shuffled = new ArrayList<>(candidates);
        Collections.shuffle(shuffled);

        // keep all non lay mines moves
        List<IncompleteMove> nonLayMines = shuffled.stream()
            .filter(m -> !(m.chosenCard().orElse(null) instanceof LayMines))
            .toList();

        List<IncompleteMove> layMinesMoves = shuffled.stream()
            .filter(m -> m.chosenCard().orElse(null) instanceof LayMines)
            .toList();

        Optional<IncompleteMove> doubleHit = layMinesMoves.stream()
            .filter(m -> countShipsOnCoordinates(m.targets(), simulatedState) == 2)
            .findFirst();

        // prune strategy: take double hit or get all single hits
        List<IncompleteMove> keptLayMines = doubleHit
            .map(List::of)
            .orElseGet(() -> layMinesMoves.stream()
                .filter(m -> countShipsOnCoordinates(m.targets(), simulatedState) == 1)
                .limit(LAY_MINES_AMOUNT)
                .toList());

        return Stream.concat(nonLayMines.stream(), keptLayMines.stream()).toList();
    }

    private Score evaluateDirectDamageMove(
        Coordinate target,
        MatchSimulation preMove,
        MatchSimulation postMove,
        int cardCost)
    {
        Score score = new Score();

        if (!shipAt(preMove, target))
        {
            score.penalizeBy(cardCost);
            return score;
        }

        int enemyId = preMove.getShipID(target);
        Coordinate enemyAfter = postMove.findShip(enemyId);

        int progressDelta = progressDifference(target, enemyAfter);
        scoreDelta(score, progressDelta, cardCost, DAMAGE_FACTOR);
        return score;
    }

    private Score evaluateLayMinesMove(
        Move move,
        MatchSimulation preMove,
        MatchSimulation postMove)
    {
        Score score = new Score();

        Map<Integer, Coordinate> preEnemy
            = playerPositions(List.of(preMove.getCurrentPlayer()), preMove);
        Map<Integer, Coordinate> postEnemy
            = playerPositions(List.of(preMove.getCurrentPlayer()), postMove);

        for (var entry : postEnemy.entrySet())
        {
            int id = entry.getKey();
            if (obstacleJustCreated(
                preEnemy.get(id),
                entry.getValue(),
                preMove,
                postMove,
                3))
            {
                score.rewardBy(CREATED_OBSTACLE);
            }
        }

        int progressDeltaSum = sumProgressDeltaOfAllEnemies(preEnemy, postEnemy);
        int targetCount = targetsOf(move, preMove).length;

        if (progressDeltaSum == 0)
        {
            score.penalizeBy(2 * targetCount * DAMAGE_FACTOR);
        }
        else
        {
            score.rewardBy(progressDeltaSum * DAMAGE_FACTOR);
        }

        return score;
    }

    private Score evaluateRamMove(
        Move move,
        MatchSimulation preMove,
        MatchSimulation postMove)
    {
        Score score = new Score();

        Coordinate enemyBefore = targetsOf(move, preMove)[0];
        int enemyId = preMove.getShipID(enemyBefore);
        Coordinate enemyAfter = postMove.findShip(enemyId);

        int progressDelta = progressDifference(enemyBefore, enemyAfter);
        int laneDelta = laneDifference(enemyBefore, enemyAfter);

        int cardCost = DAMAGE_FACTOR;
        int impact = Math.abs(progressDelta * DAMAGE_FACTOR);

        if (progressDelta == 0)
        {
            if (laneDelta != 0 && createdObstacleInRange(enemyAfter, postMove, 2))
            {
                score.rewardBy(CREATED_OBSTACLE);
            }
            else
            {
                score.penalizeBy(cardCost);
            }
            return score;
        }

        score.rewardIfBelowOtherwisePenalize(
            progressDelta,
            0,
            impact,
            impact + cardCost
        );
        return score;
    }

    private Score evaluateMovement(
        MatchSimulation preMove,
        MatchSimulation postMove,
        int cardCost)
    {
        Score score = new Score();

        int progressDelta = playerProgressGain(preMove, postMove);

        if (minimumAmountOfPlayersOnSameProgress(preMove))
        {
            int influence = Math.abs(progressDelta * DISTANCE_FACTOR);
            score.rewardIfAboveOtherwisePenalize(progressDelta, 0, influence, influence);
            return score;
        }

        Coordinate playerBefore = preMove.currentPlayerPosition();
        Coordinate playerAfter  = postMove.currentPlayerPosition();

        Coordinate leaderBefore = mostProgressedPlayer(preMove).e2();
        Coordinate leaderAfter  = mostProgressedPlayer(postMove).e2();

        int beforeDist = manhattanDistance(playerBefore, leaderBefore);
        int afterDist  = manhattanDistance(playerAfter, leaderAfter);
        int distanceDelta = afterDist - beforeDist;

        if (playerWasAndIsNextToEnemy(beforeDist, afterDist))
        {
            return score;
        }

        scoreDelta(score, distanceDelta, cardCost, DISTANCE_FACTOR);
        return score;
    }

    private Score evaluateProgressOfMostProgressedPlayer(
        MatchSimulation preMove,
        MatchSimulation postMove)
    {
        Score score = new Score();

        Coordinate before = mostProgressedPlayer(preMove).e2();
        Coordinate after  = mostProgressedPlayer(postMove).e2();

        int delta = before.progress() - after.progress();
        int influence = Math.abs(delta * DISTANCE_FACTOR);
        score.rewardIfAboveOtherwisePenalize(delta, 0, influence, influence);
        return score;
    }

    private void scoreDelta(
        Score score,
        int delta,
        int zeroPenalty,
        int factor)
    {
        if (delta == 0)
        {
            score.penalizeBy(zeroPenalty);
            return;
        }

        int influence = Math.abs(delta * factor);
        score.rewardIfBelowOtherwisePenalize(delta, 0, influence, influence);
    }

    private boolean minimumAmountOfPlayersOnSameProgress(MatchSimulation sim)
    {
        int required = sim.getActivePlayerAmount() - 1;
        int progress = sim.currentPlayerPosition().progress();

        long count = playerPositions(List.of(sim.getCurrentPlayer()), sim)
            .values()
            .stream()
            .filter(c -> c.progress() == progress)
            .count();

        return count >= required;
    }

    private boolean playerWasAndIsNextToEnemy(int before, int after)
    {
        return before == after && before <= 2;
    }

    private int sumProgressDeltaOfAllEnemies(
        Map<Integer, Coordinate> previous,
        Map<Integer, Coordinate> current)
    {
        int sum = 0;
        for (var entry : current.entrySet())
        {
            sum += progressDifference(previous.get(entry.getKey()), entry.getValue());
        }
        return sum;
    }

    private int countShipsOnCoordinates(
        Coordinate[] coordinates,
        MatchSimulation simulation)
    {
        int count = 0;
        for (Coordinate c : coordinates)
        {
            if (shipAt(simulation, c))
            {
                count++;
            }
        }
        return count;
    }

    private boolean obstacleJustCreated(
        Coordinate prePos,
        Coordinate postPos,
        MatchSimulation preMove,
        MatchSimulation postMove,
        int range)
    {
        return !createdObstacleInRange(prePos, preMove, range)
            &&  createdObstacleInRange(postPos, postMove, range);
    }

    private boolean createdObstacleInRange(Coordinate position,
                                           MatchSimulation simulation , int laneRange)
    {
        return hasObstacleInLane(position, simulation, laneRange);
    }
}
