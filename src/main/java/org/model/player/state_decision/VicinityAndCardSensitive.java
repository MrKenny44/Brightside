package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie dient der Entscheidung darüber, welcher {@link BotState} ein
 * {@link org.model.player.AdaptiveBot} als nächstes annehmen soll.
 * Diese Variante verbindet die Logik des {@link VicinitySensitive} mit der des
 * {@link CardSensitive}. Kommen beide dieser StateDecider zu einem übereinstimmenden Ergebnis, so
 * wird dieser Zustand ausgewählt. Bei Unterschieden wird standardmäßig der letzte Zustand der
 * Liste ausgewählt.</p>
 */
public class VicinityAndCardSensitive implements StateDecider
{
    private static final int RADIUS = 2;
    private final List<BotState> states;

    public VicinityAndCardSensitive(List<BotState> states)
    {
        this.states = states;
    }

    @Override
    public BotState decideOnState(Match match)
    {
        VicinitySensitive vicinitySensitive = new VicinitySensitive(states);
        BotState vicinitySense = vicinitySensitive.decideOnState(match);
        CardSensitive cardSensitive = new CardSensitive(states);
        BotState cardSense = cardSensitive.decideOnState(match);
        if(vicinitySense == cardSense)
        {
            return cardSense;
        }
        return states.getLast();
    }

    public int radius()
    {
        return RADIUS;
    }

    public List<BotState> states()
    {
        return states;
    }
}
