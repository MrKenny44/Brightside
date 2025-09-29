package org.model.player.state_decision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.model.player.state.WaitingState;

import java.util.List;

public class WaitForOpportunityTest
{

    WaitForOpportunity waitForOpportunity;

    @BeforeEach
    void setUp()
    {
        waitForOpportunity =  new WaitForOpportunity(List.of
                (
                        new GainState(),
                        new WaitingState()
                ));
    }


    @Test
    void if_minimum_of_cards_on_hand_reached_state_is_gain_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne(),new ForwardOne(), new ForwardOne(), new ForwardOne())
                .draw(20)
                .build()
                .getSimulation();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_amount_of_cards_on_hand_is_below_minimum_state_is_waiting_state()
    {
        Match match = new SimulationSzenario(2,
            new ForwardOne(),new ForwardOne(),
            new ForwardOne(),new ForwardOne(),
            new ForwardOne(),new ForwardOne(),
            new ForwardOne(),new ForwardOne())
                .build()
                .getSimulation();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(WaitingState.class, state.getClass());
    }


    @Test
    void if_player_is_near_goal_state_is_gain_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne(),new ForwardOne())
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
                .build()
                .getSimulation();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }


}
