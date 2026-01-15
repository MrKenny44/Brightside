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

import static org.junit.jupiter.api.Assertions.*;

class MaximizeGainTest
{

    MaximizeGain maximizeGain;
    MatchSimulation matchSimulation;
    int cardPlayedFactor;

    @BeforeEach
    void setUp()
    {
        this.maximizeGain = new MaximizeGain();
        this.matchSimulation = new MatchSimulation();
        this.cardPlayedFactor = -EvaluationUtils.cardPlayedFactor;
    }

    @Test
    void forward_without_collision_is_evaluated_as_positive_behavior()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo()).build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Move fwdOne = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), fwdOne);
        int score = maximizeGain.evaluateMove(fwdOne, previousSim, matchSimulation).score();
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
        int score = maximizeGain.evaluateMove(new ForwardMove(1), previousSim, matchSimulation).score();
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
        int lowCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim1, matchSimulation).score();

        // Player is one progress behind mine
        MatchSimulation previousSim2 = new SimulationSzenario(2, new ForwardTwo(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int highCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim2, matchSimulation).score();

        assertTrue(highCost < lowCost);
    }

    @Test
    void forward_with_collision_on_ship_is_punished_according_to_cost_of_card()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne())
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        int lowCost = maximizeGain.evaluateMove(new ForwardMove(1), previousSim, matchSimulation).score();
        int highCost = maximizeGain.evaluateMove(new ForwardMove(2), previousSim, matchSimulation).score();
        assertTrue(highCost < lowCost);
    }

    @Test
    void broadside_with_no_impact_on_game_is_evaluated_as_negative()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideLeft())
                .forwardCurrentPlayer(5)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.LEFT), sim, matchSimulation).score();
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
        int lowScore = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), previousSim1, matchSimulation).score();


        MatchSimulation previousSim2 = new SimulationSzenario(2, new BroadsideRight(),new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        int highScore = maximizeGain.evaluateMove(new BroadsideMove(Direction.RIGHT), previousSim2, matchSimulation).score();
        assertTrue(highScore > lowScore);
    }

    @Test
    void broadside_that_moves_player_that_was_in_front_of_ship_to_the_front_of_another_ship_is_not_positive()
    {
        MatchSimulation sim = new SimulationSzenario(2, new BroadsideLeft(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withShipCloseBy(0,-1)
                .withShipCloseBy(1,-1)
                .build();
        this.matchSimulation.createSimulation(sim.getSimulation());
        int score = maximizeGain.evaluateMove(new BroadsideMove(Direction.LEFT), sim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void hook_that_moves_you_forward_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(1, 2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target = new Coordinate(matchSimulation.currentPlayerPosition().lane()+1,
                matchSimulation.currentPlayerPosition().progress()+2);
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int score = maximizeGain.evaluateMove(new HookMove(target), previousSim, matchSimulation).score();
        assertTrue(score > 0);
    }

    @Test
    void hook_that_moves_player_only_by_one_is_evaluated_less_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(1, 2)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate target = new Coordinate(matchSimulation.currentPlayerPosition().lane()+1,
                matchSimulation.currentPlayerPosition().progress()+2);
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int highScore = maximizeGain.evaluateMove(new HookMove(target), previousSim, matchSimulation).score();


        MatchSimulation previousSim2 = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(0, 2)
                .withShipCloseBy(1,2)
                .build();
        this.matchSimulation.createSimulation(previousSim2.getSimulation());
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int lowScore = maximizeGain.evaluateMove(new HookMove(target), previousSim2, matchSimulation).score();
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
        Coordinate target = new Coordinate(matchSimulation.currentPlayerPosition().lane()+1,
                matchSimulation.currentPlayerPosition().progress()+2);
        matchSimulation.executeMove(new Hook(),new HookMove(target));
        int score = maximizeGain.evaluateMove(new HookMove(target), previousSim, matchSimulation).score();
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
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score > 0);
    }

    @Test
    void laying_a_mine_that_removes_a_mine_in_the_same_lane_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
                .withMineCloseBy(0,4)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        LayMinesMove move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void maneuver_that_progresses_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver())
                .withShipCloseBy(0,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()+2);
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()-2);
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void maneuver_that_does_not_change_progress_is_evaluated_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Maneuver(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+2, playerPos.progress());
        Move move = new ManeuverMove(target);
        matchSimulation.executeMove(new Maneuver(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()-1);
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane(), playerPos.progress()+1);
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void ram_that_does_not_change_progress_is_evaluated_negative()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress());
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void steer_that_progresses_player_is_evaluated_as_positive()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer())
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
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
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
    }

    @Test
    void steer_that_does_not_change_progress_decreases_evaluation_score_by_more_than_just_card_played_factor()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne(), new ForwardOne())
                .withRockCloseBy(-1,1)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < cardPlayedFactor);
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
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score >= Score.MAX);
    }

    @Test
    void move_that_is_responsible_for_enemy_win_is_evaluated_with_negative_winning_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne(), new Ram())
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -3)
                .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        this.matchSimulation.getSimulation().endTurn();

        Move forward = new ForwardMove(Setup.MINIMUM_BOARD_PROGRESS -2);
        this.matchSimulation.executeMove(new ForwardOne(), forward);
        this.matchSimulation.getSimulation().endTurn();

        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new RamMove(target);
        matchSimulation.executeMove(new Ram(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertEquals(Score.MIN, score);
    }

    @Test
    void prune_moves_only_keeps_lay_mines_moves_with_targets_in_range_of_players_lane()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new LayMines())
            .build();
        this.matchSimulation.createSimulation(previousSim.getSimulation());
        List<IncompleteMove> moves = matchSimulation.createCurrentlyExecutableMoves();
        List<IncompleteMove> filtered = maximizeGain.pruneMoves(moves, matchSimulation);
        // players lane = 2 = range(1,4) results in ([1,2], [1,3], [1,4], [2,3], [2,4], [3,4])
        assertEquals(6, filtered.size());
    }

    @Test
    void mine_behind_player_results_in_negative_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withMineCloseBy(1,0)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void rock_behind_player_results_in_negative_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withRockCloseBy(1,0)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void ship_behind_player_results_in_positive_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withShipCloseBy(1,0)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void mine_behind_player_by_2_results_in_negative_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withMineCloseBy(1,-1)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void rock_behind_player_by_2_results_in_negative_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withRockCloseBy(1,-1)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void ship_behind_player_by_2_results_in_positive_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(5)
                .withShipCloseBy(1,-1)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void mine_in_front_player_results_in_negative_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(1,2)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void rock_in_front_player_results_in_lower_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withRockCloseBy(1,2)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();


        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void ship_in_front_player_results_in_lower_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(1,2)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();

        assertTrue(highScore > lowScore);
    }

    @Test
    void ship_in_front_player_by_2_results_in_lower_score()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne())
                .forwardCurrentPlayer(2)
                .withShipCloseBy(1,3)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPos = matchSimulation.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPos.lane()+1, playerPos.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int lowScore = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        matchSimulation.createSimulation(previousSim.getSimulation());
        target = new Coordinate(playerPos.lane()-1, playerPos.progress()+1);
        move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int highScore = maximizeGain.evaluateMove(move,previousSim, matchSimulation).score();
        assertTrue(highScore > lowScore);
    }

    @Test
    void if_move_does_not_resolve_in_position_change_a_favorable_position_is_not_rewarded()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne(), new LayMines())
                .forwardCurrentPlayer(4)
                .withShipCloseBy(0,-1)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Move move = createLayMinesMove();
        matchSimulation.executeMove(new LayMines(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();
        assertTrue(score < 0);
    }

    @Test
    void if_move_does_resolve_in_position_change_a_favorable_position_is_rewarded()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new Steer(),new ForwardOne())
                .forwardCurrentPlayer(4)
                .withShipCloseBy(0,-1)
                .withShipCloseBy(1,0)
                .build();

        matchSimulation.createSimulation(previousSim.getSimulation());
        Coordinate playerPosition = previousSim.currentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1,
                playerPosition.progress()+1);
        Move move = new SteerMove(target);
        matchSimulation.executeMove(new Steer(), move);
        int score = maximizeGain.evaluateMove(move, previousSim, matchSimulation).score();

        assertTrue(score > 0);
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
