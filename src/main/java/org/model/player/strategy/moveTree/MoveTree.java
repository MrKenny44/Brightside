package org.model.player.strategy.moveTree;

import org.model.cards.Card;
import org.model.moves.Move;
import org.model.player.strategy.MatchSimulation;

import java.util.List;
import java.util.Map;

public class MoveTree {

    MoveTreeNode root;

    public MoveTree(MatchSimulation matchSimulation)
    {
        this.root = new MoveTreeNode(null);

        buildTree(root, matchSimulation);
    }

    public MoveTreeNode getRoot()
    {
        return root;
    }


    public void buildTree(MoveTreeNode node, MatchSimulation matchSimulation)
    {
        Map<Card, List<Move>> moveMap = matchSimulation.createMoveMap();
        if(moveMap.isEmpty())
        {
            return;
        }

        for (Card card : moveMap.keySet())
        {
            for (Move move : moveMap.get(card))
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());
                nextSimulation.executeMove(card, move);
                buildTree(child, nextSimulation);
            }
        }

    }

    public int getTreeHeight(MoveTreeNode node)
    {
        if(node == null) {
            return -1;
        }
        int height = -1;

        for(MoveTreeNode n : node.getChildren()){
            height = Math.max(height, getTreeHeight(n));
        }
        return height + 1;
    }

    public void printTree(MoveTreeNode node, String prefix)
    {
        if (node == null) return;

        if (node.getParent() == null)
        {
            System.out.println("ROOOT");
        } else
        {
            System.out.println(prefix + "└─ " + node);
        }

        for (MoveTreeNode child : node.getChildren())
        {
            printTree(child, prefix + "   ");
        }
    }

    public MoveTreeNode findHighestScoreNode()
    {
        return findBestNode(root);
    }

    private MoveTreeNode findBestNode(MoveTreeNode rootNode)
    {
        return null;
    }




}
