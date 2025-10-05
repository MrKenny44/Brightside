package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie dient der Entscheidung darüber, welcher {@link BotState} ein
 * {@link org.model.player.AdaptiveBot} als Nächstes annehmen soll.
 * Ein Dummy StateDecider soll einen statischen Zustand zurückgeben, sodass statisches
 * Verhalten von Computergegnern auch im adaptiven Fall ermöglicht wird.</p>
 */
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
