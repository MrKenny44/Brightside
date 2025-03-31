package org.model.player.strategy;

import org.model.match.Match;
import org.model.moves.Move;

import java.util.List;

public interface BotStrategy {

    List<Move> evaluate(Match match);

    int calculateScore(Move move, MatchSimulation previous, MatchSimulation current);

}
