package org.model.model.player.strategy.moveTree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.model.player.strategy.SimulationSzenario;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.model.moves.SteerMove;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MatchSimulation;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.moveTree.MoveTree;
import org.model.player.strategy.moveTree.MoveTreeNode;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoveTreeTest {

    MatchSimulation matchSim;
    BotStrategy botStrategy;

    @BeforeEach
    void setUp() {
        matchSim = new MatchSimulation();
        botStrategy = new MaximizeGain();
        // 8 Handkarten ist die absolute  Obergrenze (6-10sek Runtime für Aufbau des Baums)
        //matchSim.getSimulation().findPlayerInActives(matchSim.getSimulation().getCurrentPlayer()).getLoadout().drawCards(5);
        //moveTree.printTree(moveTree.getRoot(), "");
    }

    @Test
    void print_tree()
    {
        //Match match = createMatch(new ForwardOne(), new ForwardTwo(),  new LayMines());
        //Match match = createMatch(new ForwardOne(), new ForwardTwo(),new ForwardTwo(),new Steer(), new Steer(), new Steer(),  new LayMines(), new BroadsideLeft(), new BroadsideRight(), new Hook(), new Ram(), new Maneuver());
        Match match = createMatch(new ForwardOne(), new ForwardTwo(),new ForwardTwo(),new Steer(), new Steer(), new Steer(), new LayMines());
        matchSim.createSimulation(match);
        matchSim.getSimulation().findPlayerInActives(matchSim.getSimulation().getCurrentPlayer()).getLoadout().drawCards(9);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        moveTree.printTree(moveTree.getRoot(), "");
        assertTrue(true);
    }

    @Test
    void when_constructing_tree_tree_height_is_maximum_of_moves_played_consecutively() {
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
        moveTree.printTree(moveTree.getRoot(), "");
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
    void when_no_moves_are_available_tree_height_should_be_zero()
    {
        Match match = createMatch();
        matchSim.createSimulation(match);
        matchSim.getSimulation().findPlayerInActives(matchSim.getSimulation().getCurrentPlayer()).getLoadout().setHand(null);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        moveTree.printTree(moveTree.getRoot(), "");
        assertEquals(0, moveTree.getTreeHeight(moveTree.getRoot()));
    }

    @Test
    void if_root_is_null_tree_height_is_negative_one()
    {
        Match match = createMatch();
        matchSim.createSimulation(match);
        matchSim.getSimulation().findPlayerInActives(matchSim.getSimulation().getCurrentPlayer()).getLoadout().setHand(null);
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
        matchSim.getSimulation().findPlayerInActives(matchSim.getSimulation().getCurrentPlayer()).getLoadout().drawCards(10);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy, 4);
        moveTree.printTree(moveTree.getRoot(), "");
        assertEquals(moveTree.getMaxNumberOfSequentialMoves(), moveTree.getTreeHeight(moveTree.getRoot()));
    }

    @Test
    void if_best_move_is_below_decision_threshold_no_moves_are_selected()
    {
        Match match = createMatch(new LayMines());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        List<Move> shouldBeEmpty = moveTree.findSmartestMoves();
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
        List<Move> calculatedSequence = moveTree.findSmartestMoves();
        assertTrue(optimalSequence.getFirst().getClass().equals(calculatedSequence.getFirst().getClass())
                        && optimalSequence.get(1).getClass().equals(calculatedSequence.get(1).getClass())
                        && optimalSequence.get(2).getClass().equals(calculatedSequence.get(2).getClass()));
    }

    private Match createMatch(Card... cards) {
        return new Setup()
                .withBoard(5,8)
                .withPlayers(2)
                .withCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
    }

}
