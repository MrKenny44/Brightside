package org.model.player.stateDecision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.BroadsideLeft;
import org.model.cards.ForwardOne;
import org.model.cards.Maneuver;
import org.model.cards.Ram;
import org.model.match.Match;
import org.model.player.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.PainState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CardSensitiveTest
{
    CardSensitive cardSensitive;

    @BeforeEach
    void setUp()
    {
        cardSensitive = new CardSensitive(List.of
                (
                        new GainState(),
                        new PainState()
                ));
    }

    @Test
    void if_player_doesnt_reach_the_minimum_amount_of_interactive_cards_state_is_gain()
    {
        Match match = new SimulationSzenario(2,new ForwardOne())
                .build()
                .getSimulation();
        BotState state = cardSensitive.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_player_reaches_the_minimum_amount_of_interactive_cards_state_is_pain()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver(), new BroadsideLeft())
                .draw(4)
                .forwardCurrentPlayer(4)
                .withShipCloseBy(1,0)
                .build()
                .getSimulation();
        BotState state = cardSensitive.decideOnState(match);
        assertEquals(PainState.class, state.getClass());
    }
}
