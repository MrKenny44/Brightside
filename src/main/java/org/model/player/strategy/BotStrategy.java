package org.model.player.strategy;

import org.model.match.Match;
import org.model.moves.Move;

import java.util.List;

public interface BotStrategy {

    List<Move> findOptimalMoveSequence(Match match);

    int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current);

}
