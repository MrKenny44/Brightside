package org.model.player.strategy;

import org.model.match.Match;
import org.model.moves.Move;

import java.util.List;

public interface BotStrategy
{

    List<CardMoveRelation> findOptimalMoveSequence(Match match);

    int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current);

    default int evaluateEndPosition(MatchSimulation current)
    {
        return 0;
    }

    default List<Move> layMinesFilter(List<Move> all, MatchSimulation simulation)
    {
        return all;
    }

}
