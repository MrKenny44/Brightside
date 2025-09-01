package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

public class Dummy implements StateDecider
{

    BotState botState;

    public Dummy(List<BotState> botState)
    {
        this.botState = botState.getFirst();
    }


    @Override
    public BotState decideOnState(Match match)
    {
        return botState;
    }

    @Override
    public List<BotState> states()
    {
        return List.of(botState);
    }
}
