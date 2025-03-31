package org.model.player.strategy;

import org.model.cards.Card;
import org.model.match.Match;
import org.model.moves.Move;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.List;

public class MaximizeGain implements BotStrategy {

    MoveTree moveTree;

    @Override
    public List<Move> evaluate(Match match)
    {   //creatematchsim
        //new movetree(matchsim)
        //match.findPlayerInActives(match.getCurrentPlayer()).getLoadout().getHand();




        return List.of();
    }
}
