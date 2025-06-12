package org.model.player.stateDecision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.player.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.PainState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VicinitySensitiveTest
{

    VicinitySensitive vicinitySensitive;

    @BeforeEach
    void setUp()
    {
            vicinitySensitive = new VicinitySensitive(List.of
                    (
                    new GainState(),
                    new PainState()
                    ));

    }

    @Test
    void if_no_players_are_around_state_is_GainState()
    {
        Match match = new SimulationSzenario(2, new ForwardOne())
                .forwardCurrentPlayer(vicinitySensitive.radius()+1)
                .build()
                .getSimulation();
        BotState state = vicinitySensitive.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_players_are_within_the_detected_radius_state_is_PainState()
    {
        Match match  = new SimulationSzenario(3, new ForwardOne())
                .forwardCurrentPlayer(vicinitySensitive.radius()+1)
                .withShipCloseBy(1, vicinitySensitive.radius())
                .withShipCloseBy(0,vicinitySensitive.radius())
                .build()
                .getSimulation();
        BotState state = vicinitySensitive.decideOnState(match);
        assertEquals(PainState.class, state.getClass());
    }
}
