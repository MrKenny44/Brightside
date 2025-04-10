package org.model.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.player.strategy.MatchSimulation;
import org.model.player.strategy.MaximizeGain;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MaximizeGainTest {

    MaximizeGain maximizeGain;
    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp() {
        this.maximizeGain = new MaximizeGain();
        this.matchSimulation = new MatchSimulation();
    }

    @Test
    void forward_without_collision_is_evaluated_as_positive_behavior()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo()).build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move fwdOne = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), fwdOne);

        assertTrue(maximizeGain.evaluateMove(fwdOne, previousSim, matchSimulation) > 0);
    }

    @Test
    void forward_with_collision_is_evaluated_as_negative_behavior()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne())
                .withMineCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(1));
        assertTrue(maximizeGain.evaluateMove(new ForwardMove(1), previousSim, matchSimulation) < 0);
    }

    @Test
    void forward_with_collision_that_ends_on_mine_is_evaluated_negative_and_takes_cost_of_card_into_account()
    {
        // Player is two progress behind Mine
        MatchSimulation previousSim1 = new SimulationSzenario(2, new ForwardTwo(), new ForwardOne())
                .forwardCurrentPlayer()
                .withMineCloseBy(0,2)
                .build();
        this.matchSimulation.createSimulation(previousSim1.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int lowCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim1, matchSimulation);
        System.out.println("L" + lowCost);

        // Player is one progress behind mine
        MatchSimulation previousSim2 = new SimulationSzenario(2, new ForwardTwo(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer()
                .forwardCurrentPlayer()
                .withMineCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int highCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim2, matchSimulation);
        System.out.println("H" + highCost);

        assertTrue(highCost < lowCost);
    }

    @Test
    void forward_with_collision_on_ship_is_punished_according_to_cost_of_card()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne())
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        int lowCost = maximizeGain.evaluateMove(new ForwardMove(1), previousSim, matchSimulation);
        int highCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim, matchSimulation);
        System.out.println("L" + lowCost);
        System.out.println("H" + highCost);
        assertTrue(highCost < lowCost);
    }

    @Test
    void broadside_with_no_impact_is_evaluated_as_negative()
    {/*
        Match match = createMatch(new BroadsideRight());
        this.matchSimulation.createSimulation(match);

        MatchSimulation previousSim = new MatchSimulation();
        previousSim.createSimulation(matchSimulation.getSimulation());
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(1));
        int a = maximizeGain.evaluateMove(new ForwardMove(1), previousSim, matchSimulation);*/
    }


}
