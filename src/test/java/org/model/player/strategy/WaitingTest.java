package org.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.BroadsideLeft;
import org.model.cards.ForwardOne;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.player.SimulationSzenario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WaitingTest
{
    Waiting waiting;
    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp()
    {
        this.waiting = new Waiting();
        this.matchSimulation = new MatchSimulation();
    }

    @Test
    void does_nothing_ever()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne())
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move fwdOne = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), fwdOne);
        int score = waiting.evaluateMove(fwdOne, previousSim, matchSimulation);
        assertEquals(-1, score);
    }
}
