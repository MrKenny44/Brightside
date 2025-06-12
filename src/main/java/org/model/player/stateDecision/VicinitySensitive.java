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
        if(playersInRadius(match))
        {
            return states.get(1);
        }
        return states.getFirst();
    }

    private boolean playersInRadius(Match match)
    {
        int playerAmount = match.activePlayers().size();
        int actualAmount = 0;
        int minimumAmount = Math.min(2, playerAmount/2);
        Coordinate currentPlayer = match.currentPlayerPosition();
        for(Map.Entry<Coordinate, Entity> entry : match.board().boardLayout().entrySet())
        {
            if(entry.getKey() != currentPlayer && entry.getValue() instanceof Ship)
            {
                int laneDelta = Math.abs(currentPlayer.lane() - entry.getKey().lane());
                int progressDelta = Math.abs(currentPlayer.progress() - entry.getKey().progress());
                if (laneDelta <= radius && progressDelta <= radius)
                {
                    if(++actualAmount > minimumAmount)
                    {
                        return true;
                    }

                }
            }

        }
        return false;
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
