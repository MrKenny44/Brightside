package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.Move;

import java.util.List;

public interface BotStrategy
{

    List<IncompleteMove> findOptimalMoveSequence(Match match);

    int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current);

    default List<IncompleteMove> layMinesFilter(List<IncompleteMove> all,
                                                MatchSimulation simulation)
    {
        return List.of();
    }

}
