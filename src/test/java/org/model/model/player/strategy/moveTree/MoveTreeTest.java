package org.model.model.player.strategy.moveTree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MatchSimulation;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.moveTree.MoveTree;
import org.model.player.strategy.moveTree.MoveTreeNode;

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
        Match match = createMatch(new ForwardOne(), new ForwardTwo(), new LayMines());
        matchSim.createSimulation(match);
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
        Match match = createMatch(new ForwardOne(), new ForwardTwo(), new LayMines());
        matchSim.createSimulation(match);
        MoveTree moveTree = new MoveTree(matchSim, botStrategy);
        moveTree.printTree(moveTree.getRoot(), "");
        assertEquals(12, moveTree.getRoot().getChildren().size()); // possible LayMinesMoves: 12 13 14 15 23 24 25 34 35 45 = 10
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

    private Match createMatch(Card... cards) {
        return new Setup()
                .withPlayers(2)
                .withCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
    }

}
