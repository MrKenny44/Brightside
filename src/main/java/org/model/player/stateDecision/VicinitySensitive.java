package org.model.player.stateDecision;

import org.model.match.Match;
import org.model.player.state.BotState;

public class VicinitySensitive implements StateDecider
{


    @Override
    public BotState decideOnState(Match match)
    {
        return null;
    }


    private boolean playersInRadius(Match match)
    {
        return false;
    }
}
