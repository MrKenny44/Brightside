package org.model.player.stateDecision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

public class PhaseDriven implements StateDecider
{
    List<StateDecider> stateDeciders;
    StateDecider currentStateDecider;

    public PhaseDriven(List<StateDecider> stateDeciders)
    {
        this.stateDeciders = stateDeciders;
        currentStateDecider = stateDeciders.getFirst();
    }

    @Override
    public BotState decideOnState(Match match)
    {
        int playerProgress = match.currentPlayerPosition().progress();
        int phaseRange = (int) Math.ceil((double) match.maxProgress() / stateDeciders.size());
        int idx = playerProgress / phaseRange;
        if (idx >= stateDeciders.size())
        {
            idx = stateDeciders.size() - 1;
        }
        currentStateDecider = stateDeciders.get(idx);
        return currentStateDecider.decideOnState(match);
    }

    @Override
    public List<BotState> states()
    {
        return List.of();
    }

    public List<StateDecider> stateDeciders()
    {
        return stateDeciders;
    }



}
