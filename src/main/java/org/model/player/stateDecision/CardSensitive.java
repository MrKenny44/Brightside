package org.model.player.stateDecision;

import org.model.board.Coordinate;
import org.model.cards.BroadsideLeft;
import org.model.cards.BroadsideRight;
import org.model.cards.*;
import org.model.cards.Ram;
import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.ArrayList;
import java.util.List;

public class CardSensitive implements StateDecider
{
    private final List<BotState> states;
    private final int minimumAmount = 3;
    private final List<String> interactionCards ;

    public CardSensitive(List<BotState> states)
    {
        this.states = states;
        interactionCards = new ArrayList<>();
        interactionCards.add(BroadsideRight.class.getSimpleName());
        interactionCards.add(BroadsideLeft.class.getSimpleName());
        interactionCards.add(Hook.class.getSimpleName());
        interactionCards.add(Ram.class.getSimpleName());
        interactionCards.add(Maneuver.class.getSimpleName());
    }

    @Override
    public BotState decideOnState(Match match)
    {
        if (minimumAmountOfInteractionsGiven(match))
        {
            return states.get(1);
        }
        return states.getFirst();
    }

    /**
     * F1,F2,S
     * H,R,M,BL/R,LM
     *
     *
     * @param match
     * @return
     */

    private boolean minimumAmountOfInteractionsGiven(Match match)
    {
        List<Card> hand = match.findPlayerInActives(match.currentPlayer()).loadout().hand();
        int actualAmount = 0;
        Coordinate playerPosition = match.currentPlayerPosition();
        int player = match.currentPlayer();
        for (Card c : hand)
        {
            if (interactionCards.contains(c.getClass().getSimpleName()))
            {
                actualAmount += c.possibleTargets(match.board(), playerPosition, player).size();
            }
        }
        return actualAmount >= minimumAmount;
    }

    public List<BotState> states()
    {
        return states;
    }
}
