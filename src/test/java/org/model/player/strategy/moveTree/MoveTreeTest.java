package org.model.player.strategy.moveTree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.SimulationSzenario;
import org.model.player.strategy.*;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.moves.SteerMove;

import javax.naming.BinaryRefAddr;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoveTreeTest
{

    MatchSimulation matchSim;
    BotStrategy botStrategy;

    @BeforeEach
    void setUp()
    {
        matchSim = new MatchSimulation();
        botStrategy = new MaximizeGain();
    }

    /*
    @Test
    void time_tree_creation()
    {
        Match match = createMatch(new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(),new Steer(), new Steer(), new Steer());
        matchSim.createSimulation(match);
        matchSim.getSimulation()
                .findPlayerInActives(matchSim.getSimulation().currentPlayer())
                .loadout()
                .drawCards(9);
        Long startingTime = System.currentTimeMillis();
        new MoveTree(matchSim, botStrategy);
        Long currentTime = System.currentTimeMillis();
        System.out.println(currentTime - startingTime + "ms");
        //assertTrue(currentTime-startingTime < 10000);
    }

// all cards: new ForwardOne(), new ForwardOne(), new ForwardTwo(), new Steer(), new Steer(), new Steer(), new LayMines(), new Hook(), new Ram(), new Maneuver(), new BroadsideRight(), new BroadsideLeft()

*/
/*
    @Test
    void print_tree()
    {
        long currTime = System.currentTimeMillis();
        //System.out.println("Before Time: " + currTime);
        Match match = createMatch(
                new ForwardOne(), new ForwardOne(),
                new ForwardTwo(), new Steer(),
                new Steer(), new Steer(),
                new LayMines(), new Hook(),
                new Ram(), new Maneuver(),
                new BroadsideRight(), new BroadsideLeft()
                /*
                new BroadsideRight(), new BroadsideRight(),
                new BroadsideRight(), new BroadsideRight(),
                new BroadsideRight(), new BroadsideRight(),
                new BroadsideRight(), new BroadsideRight()*/



                /*new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne(),
                new ForwardOne(),new ForwardOne()
                );

        matchSim.createSimulation(match);
        matchSim.getSimulation()
                .findPlayerInActives(matchSim.getSimulation().currentPlayer())
                .loadout()
                .drawCards(20);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        moveTree.printTree(moveTree.getRoot(), "");
        //System.out.println("Nodes" + moveTree.currentNumberOfNodes);
        System.out.println("Time passed: " + (System.currentTimeMillis()-currTime));

    }

    // Before changing Tree
    // Bei 7 Steer = 14 Moves: 86812
    //               13 Moves: 57197
    // Bei 6 Steer = 12 Moves: 7470
    //               11 Moves: 5369
    // Bei 5 Steer = 10 Moves: 1526

    // Nur Forwards
    // 6: 1113
    // 8: 15594

    // Nur BroadsidesLeft
    // 8: 14257
    // Nur Right
    // 8: 19484

    // Nur Maneuver
    // 8: 157

/*
    @Test
    void testing_minScore_bounds()
    {
        int minScore = -10;

        for (int i = 0; i<20;i++ )
        {
            System.out.println("CurrentHeight:" + i + " " +(minScore + (i*(i/2))));
        }
    }
*/

    @Test
    void when_constructing_tree_tree_height_is_maximum_of_moves_played_consecutively()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo(), new LayMines());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        assertEquals(3, moveTree.getTreeHeight(moveTree.getRoot()));
    }

    @Test
    void when_constructing_tree_number_of_root_children_is_equal_to_possible_moves_regarding_players_hand()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo(), new Steer());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        assertEquals(4, moveTree.getRoot().getChildren().size());
    }

    @Test
    void when_constructing_tree_number_of_child_node_children_is_equal_to_possible_moves_in_that_state()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        MoveTreeNode child = moveTree.getRoot().getChildren().getFirst();
        assertEquals(1, child.getChildren().size());
    }

    @Test
    void when_no_moves_are_available_tree_height_is_zero()
    {
        Match match = createMatch(new Hook(), new Hook(), new Hook());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        assertEquals(0, moveTree.getTreeHeight(moveTree.getRoot()));
    }

    @Test
    void if_root_is_null_tree_height_is_negative_one()
    {
        Match match = createMatch();
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        assertEquals(-1, moveTree.getTreeHeight(null));
    }

    @Test
    void if_score_is_below_minimum_score_node_does_not_create_child_nodes()
    {
        MatchSimulation match = new SimulationSzenario(2, new ForwardTwo(), new ForwardTwo())
                .withMineCloseBy(0,1)
                .withMineCloseBy(0,2)
                .build();
        matchSim.createSimulation(match.getSimulation());
        matchSim.createMoveMap();
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        assertEquals(1, moveTree.getTreeHeight(moveTree.getRoot()));
    }

    @Test
    void if_node_depth_reaches_highest_possible_sequential_moves_node_does_not_create_child_nodes()
    {
        Match match = createMatch(new ForwardOne(), new ForwardOne(),
                new ForwardOne(), new ForwardOne(),
                new ForwardOne(), new ForwardOne(),
                new ForwardOne(), new ForwardOne());
        matchSim.createSimulation(match);
        matchSim.getSimulation()
                .findPlayerInActives(matchSim.getSimulation().currentPlayer())
                .loadout()
                .drawCards(10);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy, 4);

        assertEquals(moveTree.getMaxNumberOfSequentialMoves(), moveTree.getTreeHeight(moveTree.getRoot())-1);
    }

    @Test
    void if_best_move_is_below_decision_threshold_no_moves_are_selected()
    {
        Match match = createMatch(new LayMines());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        List<CardMoveRelation> shouldBeEmpty = moveTree.findSmartestMoves();
        assertTrue(shouldBeEmpty.isEmpty());
    }

    @Test
    void tree_finds_optimal_move_sequence_in_chronological_order()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new Steer(), new Steer())
                .withMineCloseBy(0,1)
                .withRockCloseBy(1,2)
                .withRockCloseBy(-1,2)
                .build()
                .getSimulation();
        matchSim.createSimulation(match);
        List<Move> optimalSequence = List.of(new SteerMove(null), new SteerMove(null), new ForwardMove(1));
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        List<CardMoveRelation> calculatedSequence = moveTree.findSmartestMoves();
        assertTrue(optimalSequence.getFirst().getClass().equals(calculatedSequence.getFirst().move().getClass())
                        && optimalSequence.get(1).getClass().equals(calculatedSequence.get(1).move().getClass())
                        && optimalSequence.get(2).getClass().equals(calculatedSequence.get(2).move().getClass()));
    }

    @Test
    void if_tree_contains_winning_move_highest_score_node_is_greater_than_winning_score()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new Steer(), new Steer())
                .forwardCurrentPlayer(Setup.minimumBoardProgress-2)
                .build()
                .getSimulation();
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        moveTree.findSmartestMoves();
        int score = moveTree.highestScoreNode.getScore();
        assertTrue(score >= HeuristicEvaluation.winningScore);
    }

    private Match createMatch(Card... cards)
    {
        return new Setup()
                .withBoard(5,12)
                .withHumanPlayers(2)
                .withCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
    }

}
