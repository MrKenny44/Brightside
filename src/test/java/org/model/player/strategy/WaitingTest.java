package org.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.match.MatchSimulation;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.SimulationSzenario;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WaitingTest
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
        int score = waiting.evaluateMove(fwdOne, previousSim, matchSimulation).score();
        assertEquals(Score.MIN, score);
    }
}
