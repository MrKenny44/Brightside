package org.model.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.strategy.MatchSimulation;

import static org.junit.jupiter.api.Assertions.*;

public class MatchSimulationTest {

    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp() {
        matchSimulation = new MatchSimulation();
    }

    @Test
    void if_match_is_simulated_simulation_is_not_a_reference_of_match()
    {
        Match match = new Setup().build().getMatch();
        matchSimulation.createSimulation(match);
        Match simulation = matchSimulation.getSimulation();
        assertNotEquals(match, simulation);
    }
}
