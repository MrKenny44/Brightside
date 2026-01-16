package org.model.player.strategy.move_search.move_tree;

import org.model.moves.IncompleteMove;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.match.Setup;
import org.model.SimulationSzenario;
import org.model.player.strategy.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoveTreeTest
{

    MatchSimulation matchSim;
    BotStrategy botStrategy;

    @BeforeEach
    void setUp()
    {
        matchSim = new MatchSimulation();
        botStrategy = new MaximizeGain();
    }

    // all cards: new ForwardOne(), new ForwardOne(), new ForwardTwo(), new Steer(), new Steer(), new Steer(), new LayMines(), new Hook(), new Ram(), new Maneuver(), new BroadsideRight(), new BroadsideLeft()

    @Test
    void when_constructing_tree_tree_height_is_maximum_of_moves_played_consecutively()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo(), new LayMines());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder().build();

        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();
        assertEquals(3, moveTree.treeHeight(moveTree.getRoot()));
    }

    @Test
    void when_constructing_tree_number_of_root_children_is_equal_to_possible_moves_regarding_players_hand()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo(), new Steer());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder().build();
        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();
        assertEquals(4, moveTree.getRoot().children().size());
    }

    @Test
    void when_constructing_tree_number_of_child_node_children_is_equal_to_possible_moves_in_that_state()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder().build();
        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();
        MoveTreeNode child = moveTree.getRoot().children().getFirst();
        assertEquals(1, child.children().size());
    }

    @Test
    void when_no_moves_are_available_tree_height_is_zero()
    {
        Match match = createMatch(new Hook(), new Hook(), new Hook());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder().build();
        moveTree.shutDownTimeoutIfActive();
        assertEquals(0, moveTree.treeHeight(moveTree.getRoot()));
    }

    @Test
    void if_root_is_null_tree_height_is_negative_one()
    {
        Match match = createMatch();
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder().build();
        moveTree.shutDownTimeoutIfActive();
        assertEquals(-1, moveTree.treeHeight(null));
    }

    @Test
    void if_score_is_below_minimum_score_node_does_not_create_child_nodes()
    {
        MatchSimulation match = new SimulationSzenario(2, new ForwardTwo(), new ForwardTwo())
                .withMineCloseBy(0,1)
                .withMineCloseBy(0,2)
                .build();
        matchSim.createSimulation(match.clonedMatch());

        MoveTree moveTree = new MoveTreeBuilder().build();
        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();
        assertEquals(1, moveTree.treeHeight(moveTree.getRoot()));
    }

    @Test
    void if_node_depth_reaches_highest_possible_sequential_moves_node_does_not_create_child_nodes()
    {
        Match match = createMatch(new ForwardOne(), new ForwardOne(),
                new ForwardOne(), new ForwardOne());
        matchSim.createSimulation(match);
        matchSim.clonedMatch()
                .currentPlayer()
                .loadout()
                .drawCards(10);
        MoveTree moveTree = new MoveTreeBuilder()
            .withMinimumScore(4)
            .withMaxSequentialMoves(3)
            .build();
        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();

        assertEquals(3, moveTree.treeHeight(moveTree.getRoot())-1);
    }

    @Test
    void if_best_move_is_below_decision_threshold_no_moves_are_selected()
    {
        Match match = createMatch(new ForwardOne());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder()
            .withDecisionThreshold(10)
            .build();
        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();
        List<IncompleteMove> shouldBeEmpty
            = moveTree.optimalMoveSequence(botStrategy, moveTree.allPossiblesAt(matchSim), matchSim).moveSequence();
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
                .clonedMatch();
        matchSim.createSimulation(match);
        List<Card> optimalSequence = List.of(new Steer(), new Steer(), new ForwardOne());
        MoveTree moveTree = new MoveTreeBuilder().build();
        moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        moveTree.shutDownTimeoutIfActive();
        List<IncompleteMove> calculatedSequence
            = moveTree.optimalMoveSequence(botStrategy, moveTree.allPossiblesAt(matchSim), matchSim).moveSequence();
        assertTrue(optimalSequence.getFirst().getClass().equals(calculatedSequence.getFirst().chosenCard().get().getClass())
                        && optimalSequence.get(1).getClass().equals(calculatedSequence.get(1).chosenCard().get().getClass())
                        && optimalSequence.get(2).getClass().equals(calculatedSequence.get(2).chosenCard().get().getClass()));
    }

    @Test
    void if_tree_contains_winning_move_highest_score_node_is_greater_than_winning_score()
    {
        Match match = new SimulationSzenario(2, new ForwardOne(), new Steer(), new Steer())
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
                .build()
                .clonedMatch();
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTreeBuilder().build();
        //moveTree.buildTree(moveTree.root, botStrategy, moveTree.allPossiblesAt(matchSim), matchSim);
        int score = moveTree.optimalMoveSequence(botStrategy, moveTree.allPossiblesAt(matchSim), matchSim).score().get();
        //int score = moveTree.highestScoreNode.score();
        assertTrue(score >= Score.MAX);
    }

    private Match createMatch(Card... cards)
    {
        return new Setup()
                .withBoard(5,12)
                .withHumanPlayers(2)
                .withStartingCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build();
    }


}
