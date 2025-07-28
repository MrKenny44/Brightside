package org.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.player.SimulationSzenario;
import org.model.player.strategy.moveTree.MoveTree;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class MaximizeGainTest
{

    MaximizeGain maximizeGain;
    MatchSimulation matchSimulation;
    int cardPlayedFactor;

    @BeforeEach
    void setUp()
    {
        this.maximizeGain = new MaximizeGain();
        this.matchSimulation = new MatchSimulation();
        this.cardPlayedFactor = -maximizeGain.cardPlayedFactor;
    }

    @Test
    void forward_without_collision_is_evaluated_as_positive_behavior()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo()).build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move fwdOne = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), fwdOne);
        int score = maximizeGain.evaluateMove(fwdOne, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void forward_with_collision_is_evaluated_as_negative_behavior()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne())
                .withMineCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(1));
        int score = maximizeGain.evaluateMove(new ForwardMove(1), previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void forward_with_collision_that_ends_on_mine_is_evaluated_negative_and_takes_cost_of_card_into_account()
    {
        // Player is two progress behind Mine
        MatchSimulation previousSim1 = new SimulationSzenario(2, new ForwardTwo(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withMineCloseBy(0,2)
                .build();
        this.matchSimulation.createSimulation(previousSim1.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int lowCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim1, matchSimulation);

        // Player is one progress behind mine
        MatchSimulation previousSim2 = new SimulationSzenario(2, new ForwardTwo(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int highCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim2, matchSimulation);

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
        assertTrue(highCost < lowCost);
    }

    @Test
    void broadside_with_no_impact_on_game_is_evaluated_as_negative()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideLeft())
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.LEFT), sim, matchSimulation);
        assertEquals(score, cardPlayedFactor);
    }
/*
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
*/
    @Test
    void broadside_that_avoids_a_far_away_obstacle_has_no_impact_on_evaluation()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideRight())
                .withRockCloseBy(0,5)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), sim, matchSimulation);
        assertEquals(score, cardPlayedFactor);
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
        assertEquals(score, cardPlayedFactor);
    }

    @Test
    void broadside_that_decreases_progress_is_evaluated_negative()
    {
        MatchSimulation previousSim1 = new SimulationSzenario(2, new BroadsideRight(),new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withRockCloseBy(-1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim1.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int lowScore = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), previousSim1, matchSimulation);


        MatchSimulation previousSim2 = new SimulationSzenario(2, new BroadsideRight(),new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int highScore = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), previousSim2, matchSimulation);
        assertTrue(highScore > lowScore);
    }

    @Test
    void broadside_that_doesnt_hit_other_players_and_creates_an_obstacle_for_current_player_is_evaluated_as_negative()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideRight())
                .forwardCurrentPlayer(1)
                .withRockCloseBy(-1,1)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), sim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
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
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void laying_a_mine_that_removes_a_rock_in_the_same_lane_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withRockCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        LayMinesMove move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_removes_two_rocks_is_evaluated_as_very_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withRockCloseBy(0,4)
                .withRockCloseBy(1,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        LayMinesMove move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_removes_a_mine_in_the_same_lane_it_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withMineCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        LayMinesMove move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_hits_a_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        LayMinesMove move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_blocks_own_way_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        LayMinesMove move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void maneuver_that_progresses_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver())
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()+2);
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void maneuver_that_decreases_progress_of_player_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(0,-1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()-2);
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void maneuver_that_does_not_change_progress_but_avoids_obstacle_is_evaluated_slightly_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver(), new ForwardOne())
                .withShipCloseBy(1,1)
                .forwardCurrentPlayer(1)
                .withRockCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+2, playerPos.progress());
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void maneuver_that_does_not_change_progress_and_does_not_avoid_obstacle_is_evaluated_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+2, playerPos.progress());
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void ram_that_progresses_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(0,-1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()-1);
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void ram_that_decreases_progress_of_player_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()+1);
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void ram_that_does_not_change_progress_but_avoids_obstacle_is_evaluated_slightly_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(-1,0)
                .withRockCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()-1, playerPos.progress());
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }


    @Test
    void ram_that_does_not_change_progress_and_does_not_avoid_obstacle_is_evaluated_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress());
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void steer_that_progresses_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer())
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void steer_that_decreases_progress_by_one_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withRockCloseBy(-1,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void steer_that_does_not_change_progress_decreases_evaluation_score_by_more_than_just_card_played_factor()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withRockCloseBy(-1,1)
                .withShipCloseBy(-1,-1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }
/*
    @Test
    void steer_that_avoids_obstacle_takes_positive_impact_on_evaluation_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer())
                .withRockCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation);

        MatchSimulation previousSim2 = new SimulationSzenario(2, new Steer())
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim2, matchSimulation);
        assertTrue(lowScore < highScore);

    }
*/
    @Test
    void winning_move_returns_winningScore()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(),
                new ForwardTwo())
                .draw(4)
                .forwardCurrentPlayer(Setup.minimumBoardProgress-2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move move = new ForwardMove(2);
        matchSimulation.executeMove(new ForwardTwo(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score >= HeuristicEvaluation.winningScore);
    }

    @Test
    void lay_mines_filter_filters_only_moves_with_targets_in_range_of_players_lane()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Map<Card, List<Move>> moveMap = matchSimulation.createMoveMap();
        List<Move> layMinesMoves = new ArrayList<>();
        for(Card card : moveMap.keySet())
        {
            if(card.getClass().equals(LayMines.class))
            {
                layMinesMoves.addAll(moveMap.get(card));
            }
        }
        List<Move> filtered = maximizeGain.layMinesFilter(layMinesMoves, matchSimulation);
        assertTrue(filtered.size() > 2 * maximizeGain.laneBoundsLayMines + 1);
    }

    @Test
    void ending_in_front_of_a_mine_results_in_low_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(1,2)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation);

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation);

        assertTrue(highScore > lowScore);
    }

    @Test
    void steer_that_ends_up_behind_player_by_2_is_evaluated_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(1,3)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation);
        lowScore += maximizeGain.evaluateEndPosition(matchSimulation);

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation);
        highScore += maximizeGain.evaluateEndPosition(matchSimulation);
        assertTrue(highScore > lowScore);
    }
    /*
    @Test
    void ahahaha()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne(),
                new LayMines(), new BroadsideLeft(), new Ram(), new BroadsideRight())
                .draw(10)
                .forwardCurrentPlayer(2)
                .withShipCloseBy(2, -1)
                .withShipCloseBy(3,0)
                .withMineCloseBy(1,3)
                .withRockCloseBy(2,3)
                .withShipCloseBy(3,3)
                .build();
        matchSimulation.createSimulation(previousSim.getSimulation());

        MoveTree moveTree = new MoveTree(previousSim, maximizeGain);
        System.out.println(moveTree.findSmartestMoves());
        moveTree.printTree(moveTree.getRoot(), "");

    }*/

    private LayMinesMove createLayMinesMove()
    {
        Coordinate target1 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane(),
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane() + 1,
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        return new LayMinesMove(new Coordinate[]{target1,target2});
    }

}
