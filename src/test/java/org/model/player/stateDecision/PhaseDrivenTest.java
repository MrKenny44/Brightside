package org.model.player.stateDecision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.SimulationSzenario;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.PainState;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PhaseDrivenTest
{
    PhaseDriven phaseDriven;

    @BeforeEach
    void setUp()
    {
        phaseDriven = new PhaseDriven(List.of
                (
                        new Dummy(List.of(new GainState())),
                        new Dummy(List.of(new PainState())),
                        new Dummy(List.of(new GainState()))
                ));
    }

    @Test
    void on_start_phase_driven_has_first_stateDecider_of_list()
    {
        Match match = new SimulationSzenario(2, new ForwardOne())
                .build()
                .getSimulation();
        BotState state = phaseDriven.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }
    /*
    @Test
    void if_player_moves_to_end_of_phase_range_phase_is_still_the_same()
    {
        int phaseRange = Setup.minimumBoardProgress / phaseDriven.stateDeciders().size();
        Match match = new SimulationSzenario(2, new ForwardOne())
                .forwardCurrentPlayer(phaseRange-1)
                .build()
                .getSimulation();
        BotState state = phaseDriven.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }*/

    @Test
    void if_player_moves_beyond_phase_range_phase_is_next_in_list()
    {
        int phaseRange = Setup.minimumBoardProgress / phaseDriven.stateDeciders().size();
        Match match = new SimulationSzenario(2, new ForwardOne())
                .forwardCurrentPlayer(phaseRange)
                .build()
                .getSimulation();
        BotState state = phaseDriven.decideOnState(match);
        assertEquals(PainState.class, state.getClass());
    }

    @Test
    void if_player_is_in_front_of_finish_phase_is_last_in_list()
    {
        Match match = new SimulationSzenario(2, new ForwardOne())
                .forwardCurrentPlayer(Setup.maximumBoardLane)
                .build()
                .getSimulation();
        BotState state = phaseDriven.decideOnState(match);
        assertEquals(GainState.class, state.getClass());
    }


}
