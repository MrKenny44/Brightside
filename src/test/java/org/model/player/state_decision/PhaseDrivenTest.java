package org.model.player.state_decision;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.SimulationSzenario;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.player.state.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PhaseDrivenTest
{
    PhaseDriven phaseDrivenWith3Phases;
    PhaseDriven phaseDrivenWith5Phases;

    @BeforeEach
    void setUp()
    {
        phaseDrivenWith3Phases = new PhaseDriven(List.of
            (
                new Dummy(List.of(new GainState())),
                new Dummy(List.of(new PainState())),
                new Dummy(List.of(new WaitingState()))
            ));
        phaseDrivenWith5Phases = new PhaseDriven(List.of
            (
                new Dummy(List.of(new GainState())),
                new Dummy(List.of(new PainState())),
                new Dummy(List.of(new WaitingState())),
                new Dummy(List.of(new GainState())),
                new Dummy(List.of(new PainState()))
            ));
    }

    @Test
    void if_player_is_in_front_of_finish_phase_is_last_in_list()
    {
        Match match = new SimulationSzenario(2, new ForwardOne())
            .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
            .build()
            .getSimulation();
        BotState state = phaseDrivenWith3Phases.decideOnState(match);
        assertEquals(WaitingState.class, state.getClass());
    }

    @Test
    void on_start_player_is_in_first_phase()
    {
        MatchSimulation simulation = new SimulationSzenario(2, new ForwardOne())
            .build();
        BotState state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_player_is_on_last_progress_in_phaseRange_phase_is_still_same()
    {
        MatchSimulation simulation = new SimulationSzenario(2, new ForwardOne())
            .build();
        int phaseRange = phaseDrivenWith5Phases.phaseRange(simulation.getSimulation());
        Move fwd = new ForwardMove(phaseRange-1);
        simulation.executeMove(new ForwardOne(), fwd);
        BotState state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(GainState.class, state.getClass());
    }

    @Test
    void if_player_crosses_phaseRange_next_phase_is_selected()
    {
        MatchSimulation simulation = new SimulationSzenario(2, new ForwardOne())
            .build();
        int phaseRange = phaseDrivenWith5Phases.phaseRange(simulation.getSimulation());
        Move fwd = new ForwardMove(phaseRange);
        simulation.executeMove(new ForwardOne(), fwd);
        BotState state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(PainState.class, state.getClass());
    }

    @Test
    void if_number_of_stateDeciders_is_not_dividable_by_maxProgress_player_still_can_be_in_all_specified_phases()
    {
        MatchSimulation simulation = new SimulationSzenario(2,
            new ForwardOne(), new ForwardOne(),
            new ForwardOne(),new ForwardOne(),
            new ForwardOne())
            .draw(5)
            .build();
        int phaseRange = phaseDrivenWith5Phases.phaseRange(simulation.getSimulation());
        BotState state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(GainState.class, state.getClass());

        Move fwd = new ForwardMove(phaseRange);
        simulation.executeMove(new ForwardOne(), fwd);
        state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(PainState.class, state.getClass());

        simulation.executeMove(new ForwardOne(), fwd);
        state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(WaitingState.class, state.getClass());

        simulation.executeMove(new ForwardOne(), fwd);
        state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(GainState.class, state.getClass());

        simulation.executeMove(new ForwardOne(), fwd);
        state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(PainState.class, state.getClass());

    }

    @Test
    void if_number_of_stateDeciders_is_not_dividable_by_maxProgress_last_phaseRange_has_additional_range_as_result_of_division_remainders()
    {
        MatchSimulation simulation = new SimulationSzenario(2,
            new ForwardOne(), new ForwardOne(),
            new ForwardOne(),new ForwardOne(),
            new ForwardOne())
            .draw(5)
            .build();

        int phaseRange = phaseDrivenWith5Phases.phaseRange(simulation.getSimulation());
        Move fwd = new ForwardMove(phaseRange * 4);
        simulation.executeMove(new ForwardOne(), fwd);
        BotState state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(PainState.class, state.getClass());

        assertEquals(4, simulation.getSimulation().maxProgress() - phaseRange * 4);

        fwd = new ForwardMove(2);
        simulation.executeMove(new ForwardOne(), fwd);
        state = phaseDrivenWith5Phases.decideOnState(simulation.getSimulation());
        assertEquals(PainState.class, state.getClass());
    }
}
