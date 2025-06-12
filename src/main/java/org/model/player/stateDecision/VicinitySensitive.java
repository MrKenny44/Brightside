package org.model.player.stateDecision;

import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.PainState;

import java.util.List;
import java.util.Map;

public class VicinitySensitive implements StateDecider
{

    private final int radius = 2;
    private List<BotState> states;


    public VicinitySensitive(List<BotState> states)
    {
        this.states = states;
    }

    @Override
    public BotState decideOnState(Match match)
    {
        if(playersInRadius(match, radius))
        {
            return states.get(1);
        }
        return states.getFirst();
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
