package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.Move;

import java.util.List;

public class Waiting implements BotStrategy
{
    @Override
    public List<IncompleteMove> findOptimalMoveSequence(Match match)
    {
        return List.of();
    }

    @Override
    public int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current)
    {
        //DO ABSOLUTELY NOTHING
        return -1;
    }

}
