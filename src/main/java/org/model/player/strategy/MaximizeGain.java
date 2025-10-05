package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.board.Coordinate;
import org.model.cards.LayMines;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.*;
import org.model.player.strategy.move_tree.MoveTree;
import org.model.player.strategy.move_tree.MoveTreeBuilder;
import org.util.UnderConstruction;

import java.util.ArrayList;
import java.util.List;

import static org.model.player.strategy.HeuristicEvaluation.*;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie definiert das spielerische Verhalten eines Computergegners. Dahingehend
 * durchlaufen mögliche Spielzüge einen Evaluierungsprozess, nachdem die Eignung des Spielzugs
 * innerhalb dieser Verhaltensstrategie bewertet wird.</p>
 *
 * <p>Diese Variante zielt darauf ab, Entscheidungen zu treffen, die dem Spieler möglichst großen
 * Spielfeld-Fortschritt ermöglichen. Die Interaktion mit anderen Spielern soll dabei minimal
 * gehalten werden, interaktive Karten sollen, wenn möglich, nur zur eigenen
 * Fortschrittsverbesserung eingesetzt werden. Außerdem sollen Karten die eigene Endposition auf
 * dem Spielfeld nach einem Zug berücksichtigen, sodass risikoreiche Postionen vermieden werden.
 * </p>
 */
public class MaximizeGain implements BotStrategy
{

    // influences score based on gained progress
    private final int progressFactor = 5;

    // positive influences on score
    private final int mineHitFactor = 3;


    final int laneBoundsLayMines = 2;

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
    public List<IncompleteMove> layMinesFilter(List<IncompleteMove> all, MatchSimulation simulation)
    {
        int leftBound = simulation.getCurrentPlayerPosition().lane() - laneBoundsLayMines;
        int rightBound = simulation.getCurrentPlayerPosition().lane() + laneBoundsLayMines;
        List<IncompleteMove> movesToBeRemoved = new ArrayList<>();
        for (IncompleteMove move : all)
        {
            if(move.chosenCard().isPresent() && move.chosenCard().get() instanceof LayMines)
            {
                for (Coordinate target : move.targets())
                {
                    if(target.lane() < leftBound || target.lane() > rightBound)
                    {
                        movesToBeRemoved.add(move);
                        break;
                    }
                }
            }
        }
        return movesToBeRemoved;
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

    private int evaluateEndPosition(MatchSimulation previous, MatchSimulation current)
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
