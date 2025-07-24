package org.model.player.stateDecision;

import org.model.board.Coordinate;
import org.model.match.Match;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.WaitingState;

import java.util.List;

public class WaitForOpportunity implements StateDecider
{

    private final List<BotState> states;

    private final int minimumOfRoundsPassed = 2;
    private final int minimumAmountOfCards = 7;

    public WaitForOpportunity(List<BotState> states)
    {
        this.states = states;
    }


    @Override
    public BotState decideOnState(Match match)
    {
        Player currentPlayer = match.findPlayerInActives(match.currentPlayer());
        int playerProgress = match.currentPlayerPosition().progress();
        int maxProgress = match.board().maxProgress();
        if(match.numberRounds() < minimumOfRoundsPassed)
        {
            return new WaitingState();
        }
        if(currentPlayer.loadout().hand().size() < minimumAmountOfCards
                && playerProgress <= (maxProgress - (maxProgress/3)))
        {
            return new WaitingState();
        }
        return new GainState();
    }

    @Override
    public List<BotState> states()
    {
        return states;
    }
}
