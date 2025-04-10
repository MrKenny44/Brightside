package org.model.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.*;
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
    void broadside_with_no_impact_on_game_is_evaluated_as_negative()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideLeft())
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.LEFT), sim, matchSimulation);
        assertTrue(score < 0);
    }

    @Test
    void broadside_that_avoids_a_close_by_obstacle_is_evaluated_as_positive()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideRight())
                .withRockCloseBy(0,3)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), sim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void broadside_that_avoids_a_far_away_obstacle_has_no_impact_on_evaluation()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideRight())
                .withRockCloseBy(0,5)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), sim, matchSimulation);
        assertTrue(score < 0);
    }

    @Test
    void broadside_that_avoids_an_obstacle_but_is_confronted_with_another_obstacle_has_no_impact_on_evaluation()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideRight())
                .withRockCloseBy(0,3)
                .withRockCloseBy(-1,3)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), sim, matchSimulation);
        assertTrue(score < 0);
    }

    @Test
    void hook_that_moves_you_forward_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(1, 2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+2);
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int score = maximizeGain.evaluateMove(new HookMove(target), previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void hook_that_moves_player_only_by_one_is_evaluated_less_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(1, 2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+2);
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int highScore = maximizeGain.evaluateMove(new HookMove(target), previousSim, matchSimulation);


        MatchSimulation previousSim2 = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(0, 2)
                .withShipCloseBy(1,2)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int lowScore = maximizeGain.evaluateMove(new HookMove(target), previousSim2, matchSimulation);
        System.out.println("High" + highScore + " low" + lowScore);
        assertTrue(highScore > lowScore);
    }


    @Test
    void hook_that_doesnt_move_player_at_all_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(0, 1)
                .withShipCloseBy(1,2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+2);
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int score = maximizeGain.evaluateMove(new HookMove(target), previousSim, matchSimulation);
        assertTrue(score < -1);
    }

    @Test
    void laying_a_mine_that_removes_a_rock_in_the_same_lane_without_another_player_before_it_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withRockCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target1 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane(),
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        LayMinesMove move = new LayMinesMove(new Coordinate[]{target1,target2});
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_removes_a_mine_in_the_same_lane_without_another_player_before_it_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withMineCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target1 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane(),
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        LayMinesMove move = new LayMinesMove(new Coordinate[]{target1,target2});
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_hits_a_player_without_another_player_before_it_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target1 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane(),
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        LayMinesMove move = new LayMinesMove(new Coordinate[]{target1,target2});
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_in_the_same_lane_without_another_entity_before_it_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target1 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane(),
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane()+1,
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        LayMinesMove move = new LayMinesMove(new Coordinate[]{target1,target2});
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < 0);
    }


    //TODO: Tests for evaluating lay_mines
    // same lane Nothing at +4 -> 1. ship before +4, 2. rock before +4, 3. mine before +4
    // same lane Rock/Mine at +4 -> Ship before +4
    // same lane Ship at +4 -> Ship before +4

}
