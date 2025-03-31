package org.model.model.player.strategy.moveTree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.strategy.MatchSimulation;
import org.model.player.strategy.moveTree.MoveTree;
import org.model.player.strategy.moveTree.MoveTreeNode;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoveTreeTest {

    MatchSimulation matchSim;

    @BeforeEach
    void setUp() {
        Match match = new Setup()
                .withPlayers(2)
                .withCards(List.of(new ForwardOne(), new ForwardTwo(), new LayMines()))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
        matchSim = new MatchSimulation();
        matchSim.createSimulation(match);
        // 8 Handkarten ist die absolute  Obergrenze (6-10sek Runtime für Aufbau des Baums)
        //matchSim.getSimulation().findPlayerInActives(matchSim.getSimulation().getCurrentPlayer()).getLoadout().drawCards(5);
        //moveTree.printTree(moveTree.getRoot(), "");
    }

    @Test
    void when_constructing_tree_tree_height_is_maximum_of_moves_played_consecutively() {
        MoveTree moveTree = new MoveTree(matchSim);
        assertEquals(3, moveTree.getTreeHeight(moveTree.getRoot()));
    }

    @Test
    void when_constructing_tree_number_of_root_children_is_equal_to_possible_moves_regarding_players_hand()
    {
        MoveTree moveTree = new MoveTree(matchSim);
        moveTree.printTree(moveTree.getRoot(), "");
        assertEquals(12, moveTree.getRoot().getChildren().size()); // possible LayMinesMoves: 12 13 14 15 23 24 25 34 35 45 = 10
    }

    @Test
    void when_constructing_tree_number_of_child_node_children_is_equal_to_possible_moves_in_that_state()
    {
        MoveTree moveTree = new MoveTree(matchSim);
        MoveTreeNode child = moveTree.getRoot().getChildren().getFirst();
        assertEquals(11, child.getChildren().size());
    }






}
