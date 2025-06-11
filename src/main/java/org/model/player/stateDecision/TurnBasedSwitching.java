package org.model.player.stateDecision;

import org.model.match.Match;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.PainState;

import java.util.List;

public class TurnBasedSwitching implements StateDecider
{
    List<BotState> states;

    public TurnBasedSwitching(List<BotState> states)
    {
        this.states = states;
    }

    @Override
    public BotState decideOnState(Match match)
    {
        return switchState(match.numberRounds());
    }

    private BotState switchState(int round)
    {
        return states.get((round-1) % states.size());
    }

    public void setStates(List<BotState> states)
    {
        this.states = states;
    }

    public List<BotState> states()
    {
        return states;
    }
}
