package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.match.Match;
import org.model.moves.*;
import org.model.player.strategy.moveTree.MoveTree;
import org.model.player.strategy.moveTree.MoveTreeBuilder;
import org.util.UnderConstruction;

import java.util.ArrayList;
import java.util.List;

import static org.model.player.strategy.HeuristicEvaluation.*;

public class MaximizeGain implements BotStrategy
{

    // influences score based on gained progress
    private final int progressFactor = 5;

    // positive influences on score
    private final int mineHitFactor = 3;


    final int laneBoundsLayMines = 2;

    @Override
    public List<CardMoveRelation> findOptimalMoveSequence(Match match)
    {
        MatchSimulation matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match);
        //MoveTree moveTree = new MoveTree(matchSimulation, this);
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

        int costOfCard = progressFactor;
        int score = switch (move)
        {
            case ForwardMove _ -> evaluateForwardMove(move, previous, current);
            case BroadsideMove _ -> evaluateBroadsideMove(previous, current);
            case HookMove _ -> evaluateHookMove(previous, current);
            case LayMinesMove _ -> evaluateLayMinesMove(move, previous);
            case ManeuverMove _
                    -> evaluateNonLinearMovement(previous, current, 2 * costOfCard);
            case RamMove _, SteerMove _
                    -> evaluateNonLinearMovement(previous, current, costOfCard);
			case CheatSkipToFinishLine _ ->
				throw new UnderConstruction("Cannot evaluate cheat move for now.");
        };

        score += evaluateEndPosition(previous, current);
        return score;
    }

    @Override
    public List<Move> layMinesFilter(List<Move> all, MatchSimulation simulation)
    {
        int leftBound = simulation.getCurrentPlayerPosition().lane() - laneBoundsLayMines;
        int rightBound = simulation.getCurrentPlayerPosition().lane() + laneBoundsLayMines;
        List<Move> shortenedLayMinesMoves = new ArrayList<>();
        for (Move move : all)
        {
            int targetsInBoundCunter = 0;
            Coordinate[] targets = ((LayMinesMove) move).getTargets();
            for (Coordinate target : targets)
            {
                if(target.lane() >= leftBound && target.lane() <= rightBound)
                {
                    targetsInBoundCunter++;
                    if(targetsInBoundCunter == targets.length)
                    {
                        shortenedLayMinesMoves.add(move);
                        break;
                    }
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


    private int evaluateBroadsideMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;

        // If already in front of ship -> It's unnecessary to move away
        int positionBehindCheck = evaluatePositionBehind(previous);
        if(positionBehindCheck > 0)
        {
            score -= positionBehindCheck;
        }
        return score;
    }

    private int evaluateHookMove(MatchSimulation previous, MatchSimulation current)
    {
        int progressDelta = calculateProgressDelta(previous,current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if(progressDelta <= 0)
        {
            int costOfCard = 2 * progressFactor;
            score *= costOfCard;
        }
        return score;
    }

    private int evaluateLayMinesMove(Move move, MatchSimulation previous)
    {
        Coordinate[] targets = ((LayMinesMove) move).getTargets();
        int entityHits = countEntityHts(targets, previous);
        int score = mineHitFactor * entityHits - cardPlayedFactor;
        int costOfObstacle = targets.length - entityHits;
        score -= costOfObstacle;
        return score;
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

    private int evaluateNonLinearMovement(MatchSimulation previous, MatchSimulation current,
                                          int costOfCard)
    {
        int progressDelta = calculateProgressDelta(previous, current);
        int score = (progressDelta * progressFactor) - cardPlayedFactor;
        if (progressDelta <= 0)
        {
            score -= costOfCard; // cost of card
        }
        return score;
    }

    private int calculateProgressDelta(MatchSimulation previous, MatchSimulation current)
    {
        Coordinate previousPosition = previous.getSimulation().currentPlayerPosition();
        Coordinate currentPosition = current.getSimulation().currentPlayerPosition();
        return currentPosition.progress() - previousPosition.progress();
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
