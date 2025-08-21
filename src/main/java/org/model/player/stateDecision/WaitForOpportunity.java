package org.model.player.stateDecision;

import org.model.match.Match;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.WaitingState;

import java.util.List;

public class WaitForOpportunity implements StateDecider
{

    private final List<BotState> states;

	public WaitForOpportunity(List<BotState> states)
    {
        this.states = states;
    }


    @Override
    public BotState decideOnState(Match match)
    {
        int minimumAmountOfCards = Math.min(7, match.startingLoadout().size() * 3/5);
        Player currentPlayer = match.activePlayerByID(match.currentTurn());
        int playerProgress = match.currentPlayerPosition().progress();
        int maxProgress = match.board().maxProgress();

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
