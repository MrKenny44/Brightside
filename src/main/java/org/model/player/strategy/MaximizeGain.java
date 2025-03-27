package org.model.player.strategy;

import org.model.match.Match;
import org.model.moves.Move;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.List;

public class MaximizeGain implements BotStrategy {

    MatchSimulation matchSimulation;

    MoveTree moveTree;

    @Override
    public List<Move> evaluate(Match match) {
        return List.of();
    }
}
