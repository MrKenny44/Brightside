package org.model.player.stateDecision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.match.Match;
import org.model.player.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.PainState;
import org.model.player.state.GainState;
import org.model.player.strategy.MatchSimulation;
import org.model.player.stateDecision.*;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnBasedSwitchingTest
{
    TurnBasedSwitching decisionStrategy;
    MatchSimulation matchSimulation;
    List<BotState> states;

    @BeforeEach
    void setUp()
    {
        List<BotState> botStates = List.of(new GainState(), new PainState());
        this.decisionStrategy = new TurnBasedSwitching(botStates);
        this.states = decisionStrategy.states();
        this.matchSimulation = new MatchSimulation();

    }

    @Test
    void stateDecider_switches_state_every_round_to_next_state_in_array()
    {
        int counter = 0;
        Match match = new SimulationSzenario(2)
                .build()
                .getSimulation();

        for (BotState state : states)
        {
            if (decisionStrategy.decideOnState(match).getClass() == state.getClass())
            {
                counter++;
            }
            for (int i = 0 ; i < match.activePlayers().size() ; i++)
            {
                match.endTurn();
            }
        }

        assertEquals(states.size(), counter);
    }





}
