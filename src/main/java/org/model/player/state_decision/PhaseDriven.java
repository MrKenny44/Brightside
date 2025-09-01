package org.model.player.state_decision;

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
        int phaseRange = phaseRange(match);
        int idx = playerProgress % phaseRange == 0
            ? playerProgress / phaseRange - 1
            : playerProgress / phaseRange;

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

    int phaseRange(Match match)
    {
        return match.maxProgress() / stateDeciders.size();
    }



}
