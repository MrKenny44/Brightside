package org.model.player.stateDecision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.model.player.state.WaitingState;

import java.util.List;

public class WaitingForOpportunityTest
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
    void if_2_rounds_have_not_passed_yet_state_is_waiting_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne())
                .build()
                .getSimulation();
        match.endTurn();
        match.endTurn();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(WaitingState.class, state.getClass());
    }


    @Test
    void if_2_rounds_have_passed_and_minimum_of_cards_on_hand_reached_state_is_gain_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne(),new ForwardOne(), new ForwardOne(), new ForwardOne())
                .draw(20)
                .build()
                .getSimulation();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_amount_of_cards_on_hand_is_below_minimum_state_is_waiting_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne())
                .build()
                .getSimulation();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(WaitingState.class, state.getClass());
    }

    @Test
    void if_amount_of_cards_on_hand_is_below_minimum_and_not_enough_rounds_have_passed_state_is_waiting_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne(),new ForwardOne())
                .build()
                .getSimulation();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(WaitingState.class, state.getClass());
    }

    @Test
    void if_player_is_near_goal_state_is_gain_state()
    {
        Match match = new SimulationSzenario(2,new ForwardOne(),new ForwardOne())
                .forwardCurrentPlayer(Setup.minimumBoardProgress-2)
                .build()
                .getSimulation();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        match.endTurn();
        BotState state = waitForOpportunity.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }


}
