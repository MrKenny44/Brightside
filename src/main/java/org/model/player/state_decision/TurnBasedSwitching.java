package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie dient der Entscheidung darüber, welcher {@link BotState} ein
 * {@link org.model.player.AdaptiveBot} als nächstes annehmen soll.
 * In dieser Variante wird durch die Liste an Zuständen iteriert.
 * In jedem Zug wird der nächste Zustand der Liste zurückgegeben.</p>
 */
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
