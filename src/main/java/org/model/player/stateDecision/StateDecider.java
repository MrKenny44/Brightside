package org.model.player.stateDecision;

import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;
import java.util.Map;

public interface StateDecider
{

    BotState decideOnState(Match match);

    default boolean playersInRadius(Match match, int radius)
    {
        int playerAmount = match.activePlayers().size();
        int actualAmount = 0;
        int minimumAmount = Math.min(2, playerAmount/2);
        Coordinate currentPlayer = match.currentPlayerPosition();
        for(Map.Entry<Coordinate, Entity> c : match.board().boardLayout().entrySet())
        {
            if(c.getValue() instanceof Ship)
            {
                int laneDelta = Math.abs(currentPlayer.lane() - c.getKey().lane());
                int progressDelta = Math.abs(currentPlayer.progress() - c.getKey().progress());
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

    List<BotState> states();

}
