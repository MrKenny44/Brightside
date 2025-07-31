package org.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.player.SimulationSzenario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MaximizePainTest
{
    MaximizePain maximizePain;
    MatchSimulation matchSimulation;
    int cardPlayedFactor;

    @BeforeEach
    void setUp()
    {
        this.maximizePain = new MaximizePain();
        this.matchSimulation = new MatchSimulation();
        this.cardPlayedFactor = -HeuristicEvaluation.cardPlayedFactor;
    }

    @Test
    void broadside_that_hits_an_enemy_is_evaluated_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new BroadsideLeft(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(-1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move broadsideMove = new BroadsideMove(Direction.LEFT);
        matchSimulation.executeMove(new BroadsideLeft(), broadsideMove);
        int score = maximizePain.evaluateMove(broadsideMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void broadside_that_has_no_impact_on_game_state_is_evaluated_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new BroadsideLeft(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move broadsideMove = new BroadsideMove(Direction.LEFT);
        matchSimulation.executeMove(new BroadsideLeft(), broadsideMove);
        int score = maximizePain.evaluateMove(broadsideMove, previousSim, matchSimulation);
        assertTrue(score < 0);
    }

    @Test
    void broadside_that_hits_an_enemy_but_doesnt_change_their_position_is_evaluated_negative_and_takes_cost_of_card_into_account()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new BroadsideLeft(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(-1,0)
                .withShipCloseBy(-1, -1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move broadsideMove = new BroadsideMove(Direction.LEFT);
        matchSimulation.executeMove(new BroadsideLeft(), broadsideMove);
        int score = maximizePain.evaluateMove(broadsideMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void broadside_that_obstructs_one_enemy_more_than_the_other_is_prioritized()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new BroadsideLeft(),new ForwardOne())
                .forwardCurrentPlayer(5)
                .withShipCloseBy(-1,0)
                .withShipCloseBy(-1, -2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move broadsideLeftMove = new BroadsideMove(Direction.LEFT);
        matchSimulation.executeMove(new BroadsideLeft(), broadsideLeftMove);
        int lowScore = maximizePain.evaluateMove(broadsideLeftMove, previousSim, matchSimulation);

        previousSim = new SimulationSzenario(2, new ForwardOne(), new BroadsideRight())
                .forwardCurrentPlayer(5)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move broadsideRightMove = new BroadsideMove(Direction.RIGHT);
        matchSimulation.executeMove(new BroadsideRight(), broadsideRightMove);
        int highScore = maximizePain.evaluateMove(broadsideRightMove, previousSim, matchSimulation);
        assertTrue(lowScore < highScore);
    }

    @Test
    void hook_that_hooks_an_enemy_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook(),new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(-1,2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,currentPlayerPos.progress()+2);
        Move hookMove = new HookMove(target);
        matchSimulation.executeMove(new Hook(), hookMove);
        int score = maximizePain.evaluateMove(hookMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void hook_that_hits_an_enemy_but_doesnt_change_their_position_is_evaluated_negative_and_takes_cost_of_card_into_account()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook(),new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(-1,2)
                .withShipCloseBy(-1, 1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,currentPlayerPos.progress()+2);
        Move hookMove = new HookMove(target);
        matchSimulation.executeMove(new Hook(), hookMove);
        int score = maximizePain.evaluateMove(hookMove, previousSim, matchSimulation);
        assertTrue(score < 0);
    }

    @Test
    void ram_that_decreases_enemy_progress_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(0,-1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()-1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void ram_that_increases_enemy_progress_is_evaluated_negative_and_takes_cost_of_card_into_account_and_progressDamage_into_account()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor - maximizePain.damageFactor);
    }

    @Test
    void ram_that_creates_an_obstacle_for_an_enemy_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .withRockCloseBy(2,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress());
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void ram_that_pushes_an_enemy_aside_without_creating_an_obstacle_for_him_is_evaluated_as_negative_and_takes_cost_of_card_into_account ()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress());
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void ram_that_doesnt_change_enemy_progress_is_evaluated_as_negative_and_takes_cost_of_card_into_account()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(0,-1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()-1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void ram_that_makes_an_enemy_win_is_evaluated_as_negative_win_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(Setup.minimumBoardProgress-3)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation);
        assertEquals(-HeuristicEvaluation.winningScore, score);
    }

    @Test
    void lay_mines_that_hits_an_enemy_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move layMinesMove = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), layMinesMove);
        int score = maximizePain.evaluateMove(layMinesMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void lay_mines_that_creates_an_obstacle_for_an_enemy_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(1,4)
                .withShipCloseBy(0,2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move layMinesMove = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), layMinesMove);
        int score = maximizePain.evaluateMove(layMinesMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void lay_mines_that_doesnt_hit_or_hinder_an_enemy_is_evaluated_as_negative_and_takes_cost_of_card_into_account()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(3,2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move layMinesMove = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), layMinesMove);
        int score = maximizePain.evaluateMove(layMinesMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }



    @Test
    void lay_mines_filter_that_only_has_one_enemy_target_has_a_restricted_list_size()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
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
        List<Move> filtered = maximizePain.layMinesFilter(layMinesMoves, matchSimulation);
        assertTrue(!filtered.isEmpty() && filtered.size() <= maximizePain.layMinesAmount);
    }

    @Test
    void lay_mines_filter_that_has_more_than_one_enemy_target_has_only_one_move_in_list()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
                .withShipCloseBy(1,4)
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
        List<Move> filtered = maximizePain.layMinesFilter(layMinesMoves, matchSimulation);
        assertEquals(1, filtered.size());
    }

    @Test
    void lay_mines_filter_that_has_no_one_enemy_target_has_no_move()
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
        List<Move> filtered = maximizePain.layMinesFilter(layMinesMoves, matchSimulation);
        assertTrue(filtered.isEmpty());
    }

    @Test
    void forwarding_that_increases_distance_to_other_losing_players_by_more_than_one_is_evaluated_more_negative_than_cardPlayedFactor()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .withShipCloseBy(1,1)
                .forwardCurrentPlayer(2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move forwardMove = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), forwardMove);
        int score = maximizePain.evaluateMove(forwardMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void forwarding_that_decreases_the_distance_to_the_highest_progressed_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .withShipCloseBy(1,1)
                .withShipCloseBy(2,1)
                .forwardCurrentPlayer(2)
                .withShipCloseBy(1,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move forwardMove = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), forwardMove);
        int score = maximizePain.evaluateMove(forwardMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }


    @Test
    void forwarding_that_doesnt_change_current_player_position_is_evaluated_as_negative_and_takes_cost_of_card_into_account()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(0,4)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move forwardMove = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), forwardMove);
        int score = maximizePain.evaluateMove(forwardMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }


    @Test
    void steer_that_allows_current_player_to_stay_in_the_vicinity_is_evaluated_neutral_with_cardPlayedFactor()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress()+1);
        Move steerMove = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), steerMove);
        int score = maximizePain.evaluateMove(steerMove, previousSim, matchSimulation);
        assertEquals(score, cardPlayedFactor);
    }

    @Test
    void steer_that_decreases_distance_to_most_progressed_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .withShipCloseBy(3,5)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress()+1);
        Move steerMove = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), steerMove);
        int score = maximizePain.evaluateMove(steerMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void steer_that_increases_distance_to_most_progressed_player_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(4, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(3,5)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,currentPlayerPos.progress()+1);
        Move steerMove = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), steerMove);
        int score = maximizePain.evaluateMove(steerMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void maneuver_that_allows_current_player_to_stay_in_the_vicinity_is_evaluated_neutral_with_cardPlayedFactor()
    {
        MatchSimulation previousSim = new SimulationSzenario(4, new Maneuver(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+2);
        Move maneuverMove = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), maneuverMove);
        int score = maximizePain.evaluateMove(maneuverMove, previousSim, matchSimulation);
        assertEquals(cardPlayedFactor, score);
    }

    @Test
    void maneuver_that_decreases_distance_to_most_progressed_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver(), new ForwardOne())
                .withShipCloseBy(3,5)
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+2);
        Move maneuverMove = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), maneuverMove);
        int score = maximizePain.evaluateMove(maneuverMove, previousSim, matchSimulation);
        assertTrue(score > 0);
    }

    @Test
    void maneuver_that_increases_distance_to_most_progressed_player_is_evaluated_as_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver(),
                new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(3,5)
                .withShipCloseBy(0,-1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),
                currentPlayerPos.progress()-2);
        Move maneuverMove = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), maneuverMove);
        int score = maximizePain.evaluateMove(maneuverMove, previousSim, matchSimulation);
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void if_progress_of_currently_winning_player_is_reduced_evaluation_rewards_extra()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook(),
                new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(-1,3)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,
                currentPlayerPos.progress()+3);
        Move hookMove = new HookMove(target);
        matchSimulation.executeMove(new Hook(), hookMove);
        int score = maximizePain.evaluateMove(hookMove, previousSim, matchSimulation);
        assertTrue(score > 2 * maximizePain.distanceFactor);
    }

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
        int score = maximizePain.evaluateMove(move, previousSim, matchSimulation);
        assertTrue(score >= HeuristicEvaluation.winningScore);
    }

    private LayMinesMove createLayMinesMove()
    {
        Coordinate target1 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane(),
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.getCurrentPlayerPosition().lane() + 1,
                matchSimulation.getCurrentPlayerPosition().progress()+4);
        return new LayMinesMove(new Coordinate[]{target1,target2});
    }
}
