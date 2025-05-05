package org.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;
import org.model.moves.BroadsideMove;
import org.model.moves.ForwardMove;
import org.model.moves.HookMove;
import org.model.moves.Move;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MaximizePainTest
{
    MaximizePain maximizePain;
    MatchSimulation matchSimulation;
    int cardPlayedFactor;

    @BeforeEach
    void setUp() {
        this.maximizePain = new MaximizePain();
        this.matchSimulation = new MatchSimulation();
        this.cardPlayedFactor = -maximizePain.cardPlayedFactor;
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

}
