package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;
import org.model.match.MatchSimulation;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.SimulationSzenario;


import java.util.List;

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
        this.cardPlayedFactor = -EvaluationUtils.cardPlayedFactor;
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
        int score = maximizePain.evaluateMove(broadsideMove, previousSim, matchSimulation).score();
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
        int score = maximizePain.evaluateMove(broadsideMove, previousSim, matchSimulation).score();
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
        int score = maximizePain.evaluateMove(broadsideMove, previousSim, matchSimulation).score();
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
        int lowScore = maximizePain.evaluateMove(broadsideLeftMove, previousSim, matchSimulation).score();

        previousSim = new SimulationSzenario(2, new ForwardOne(), new BroadsideRight())
                .forwardCurrentPlayer(5)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move broadsideRightMove = new BroadsideMove(Direction.RIGHT);
        matchSimulation.executeMove(new BroadsideRight(), broadsideRightMove);
        int highScore = maximizePain.evaluateMove(broadsideRightMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,currentPlayerPos.progress()+2);
        Move hookMove = new HookMove(target);
        matchSimulation.executeMove(new Hook(), hookMove);
        int score = maximizePain.evaluateMove(hookMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,currentPlayerPos.progress()+2);
        Move hookMove = new HookMove(target);
        matchSimulation.executeMove(new Hook(), hookMove);
        int score = maximizePain.evaluateMove(hookMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()-1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor - maximizePain.DAMAGE_FACTOR);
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress());
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress());
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()-1);
        Move ramMove = new RamMove(target);
        matchSimulation.executeMove(new Ram(), ramMove);
        int score = maximizePain.evaluateMove(ramMove, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void ram_that_makes_an_enemy_win_is_evaluated_as_negative_win_score()
    {
    	MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
            .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
            .build();
        Coordinate enemyPos = previousSim.currentPlayerPosition();

        previousSim.getSimulation().endTurn();
        previousSim.executeMove(new ForwardOne(), new ForwardMove(Setup.MINIMUM_BOARD_PROGRESS -3));
        this.matchSimulation.createSimulation(previousSim.getSimulation());

        Move ram = new RamMove(enemyPos);
        matchSimulation.executeMove(new Ram(), new RamMove(enemyPos));

		int ramScore = maximizePain.evaluateMove(ram, previousSim, matchSimulation).score();
		assertEquals(Score.MIN, ramScore);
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
        int score = maximizePain.evaluateMove(layMinesMove, previousSim, matchSimulation).score();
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
        int score = maximizePain.evaluateMove(layMinesMove, previousSim, matchSimulation).score();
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
        int score = maximizePain.evaluateMove(layMinesMove, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }



    @Test
    void if_only_one_lay_mines_target_available_prune_moves_only_keeps_lay_mines_with_exactly_one_target()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        List<IncompleteMove> moves = matchSimulation.createCurrentlyExecutableMoves();
        List<IncompleteMove> pruned = maximizePain.pruneMoves(moves, matchSimulation);
        // target at (2,5)
        // player at (2,1)
        //lane range (1,4) -> ([1,5], [2,5], [3,5], [4,5])
        assertEquals(4, pruned.size());
    }

    @Test
    void if_lay_mines_with_two_targets_available_prune_move_prunes_all_other_lay_mines_moves()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withShipCloseBy(0,4)
                .withShipCloseBy(1,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        List<IncompleteMove> moves = matchSimulation.createCurrentlyExecutableMoves();
        List<IncompleteMove> pruned = maximizePain.pruneMoves(moves, matchSimulation);
        assertEquals(1, pruned.size());
    }

    @Test
    void if_lay_mines_move_has_no_target_prune_moves_keeps_no_lay_mines_moves()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
            .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        List<IncompleteMove> moves = matchSimulation.createCurrentlyExecutableMoves();
        List<IncompleteMove> removes = maximizePain.pruneMoves(moves, matchSimulation);
        assertEquals(0, removes.size());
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
        int score = maximizePain.evaluateMove(forwardMove, previousSim, matchSimulation).score();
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
        int score = maximizePain.evaluateMove(forwardMove, previousSim, matchSimulation).score();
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
        int score = maximizePain.evaluateMove(forwardMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress()+1);
        Move steerMove = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), steerMove);
        int score = maximizePain.evaluateMove(steerMove, previousSim, matchSimulation).score();
        assertEquals(score, cardPlayedFactor);
    }

    @Test
    void steer_that_decreases_distance_to_most_progressed_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .withShipCloseBy(3,5)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()+1,currentPlayerPos.progress()+1);
        Move steerMove = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), steerMove);
        int score = maximizePain.evaluateMove(steerMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,currentPlayerPos.progress()+1);
        Move steerMove = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), steerMove);
        int score = maximizePain.evaluateMove(steerMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+2);
        Move maneuverMove = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), maneuverMove);
        int score = maximizePain.evaluateMove(maneuverMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),currentPlayerPos.progress()+2);
        Move maneuverMove = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), maneuverMove);
        int score = maximizePain.evaluateMove(maneuverMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane(),
                currentPlayerPos.progress()-2);
        Move maneuverMove = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), maneuverMove);
        int score = maximizePain.evaluateMove(maneuverMove, previousSim, matchSimulation).score();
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
        Coordinate currentPlayerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(currentPlayerPos.lane()-1,
                currentPlayerPos.progress()+3);
        Move hookMove = new HookMove(target);
        matchSimulation.executeMove(new Hook(), hookMove);
        int score = maximizePain.evaluateMove(hookMove, previousSim, matchSimulation).score();
        assertTrue(score > 2 * maximizePain.DISTANCE_FACTOR);
    }

    @Test
    void winning_move_returns_winningScore()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(),
                new ForwardTwo())
                .draw(4)
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move move = new ForwardMove(2);
        matchSimulation.executeMove(new ForwardTwo(), move);
        int score = maximizePain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score >= Score.MAX);
    }

    private LayMinesMove createLayMinesMove()
    {
        Coordinate target1 = new Coordinate(matchSimulation.currentPlayerPosition().lane(),
                matchSimulation.currentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(matchSimulation.currentPlayerPosition().lane() + 1,
                matchSimulation.currentPlayerPosition().progress()+4);
        return new LayMinesMove(new Coordinate[]{target1,target2});
    }
}
