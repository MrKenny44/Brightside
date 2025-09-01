package org.model.player.state_decision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.cards.Maneuver;
import org.model.cards.Ram;
import org.model.match.Match;
import org.model.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.PainState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VicinityAndCardSensitiveTest
{
    VicinityAndCardSensitive vicinityAndCardSensitive;

    @BeforeEach
    void setUp()
    {
        vicinityAndCardSensitive = new VicinityAndCardSensitive(List.of
                (
                        new GainState(),
                        new PainState(),
                        new GainState()
                ));
    }

    @Test
    void if_no_players_are_around_state_is_GainState()
    {
        Match match = new SimulationSzenario(2, new ForwardOne())
                .forwardCurrentPlayer(vicinityAndCardSensitive.radius()+1)
                .build()
                .getSimulation();
        BotState state = vicinityAndCardSensitive.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_minimum_amount_of_players_are_in_radius_and_minimum_amount_of_interaction_cards_are_in_hand_state_is_PainState()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new Maneuver(), new Ram())
                .draw(5)
                .forwardCurrentPlayer(vicinityAndCardSensitive.radius()+1)
                .withShipCloseBy(0,1)
                .withShipCloseBy(-1,1)
                .build()
                .getSimulation();
        BotState state = vicinityAndCardSensitive.decideOnState(match);
        assertEquals(PainState.class, state.getClass());
    }

    @Test
    void if_minimum_amount_of_players_are_in_radius_and_minimum_amount_of_interaction_cards_are_NOT_in_hand_state_is_GainState()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new Maneuver())
                .draw(5)
                .forwardCurrentPlayer(vicinityAndCardSensitive.radius()-1)
                .withShipCloseBy(0,1)
                .withShipCloseBy(-1,1)
                .build()
                .getSimulation();
        BotState state = vicinityAndCardSensitive.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_minimum_amount_of_players_are_NOT_in_radius_and_minimum_amount_of_interaction_cards_are_in_hand_state_is_GainState()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new Maneuver(), new Ram())
                .draw(5)
                .forwardCurrentPlayer(vicinityAndCardSensitive.radius())
                .withShipCloseBy(0,3)
                .withShipCloseBy(-1,3)
                .build()
                .getSimulation();
        BotState state = vicinityAndCardSensitive.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }



}
