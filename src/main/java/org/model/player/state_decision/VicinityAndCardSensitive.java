package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

public class VicinityAndCardSensitive implements StateDecider
{
    private final int radius = 2;
    private final List<BotState> states;

    public VicinityAndCardSensitive(List<BotState> states)
    {
        this.states = states;
    }

    @Override
    public BotState decideOnState(Match match)
    {
        VicinitySensitive vicinitySensitive = new VicinitySensitive(states);
        BotState vicinitySense = vicinitySensitive.decideOnState(match);
        CardSensitive cardSensitive = new CardSensitive(states);
        BotState cardSense = cardSensitive.decideOnState(match);
        if(vicinitySense == cardSense)
        {
            return cardSense;
        }
        return states.getLast();
    }

    public int radius()
    {
        return radius;
    }

    public List<BotState> states()
    {
        return states;
    }

}
