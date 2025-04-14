package org.model.player.strategy.moveTree;

import org.model.cards.Card;
import org.model.cards.LayMines;
import org.model.moves.Move;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MatchSimulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MoveTree {

    MoveTreeNode root;

    MoveTreeNode highestScoreNode;

    BotStrategy strategy;

    // tree optimization parameters
    private final int minimumScore = -10;
    public final int decisionThreshold = 1;
    private int maxNumberOfSequentialMoves = 7;

    boolean containsWinningMove = false;


    public MoveTree(MatchSimulation matchSimulation, BotStrategy botStrategy)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.strategy = botStrategy;
        buildTree(root, matchSimulation);
    }

    public MoveTree(MatchSimulation matchSimulation, BotStrategy botStrategy, int maxNumberOfSequentialMoves)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.strategy = botStrategy;
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        buildTree(root, matchSimulation);
    }

    public MoveTreeNode getRoot()
    {
        return root;
    }


    public void buildTree(MoveTreeNode node, MatchSimulation matchSimulation)
    {
        /*
            Vorauswahl an Moves Anzahl = 10
            Priorisierung von bestimmten Karten
            Abbruch wenn Score < -10
            Maximale Tiefe festlegen
         */

        if(containsWinningMove) {
            return;
        }

        if(node.getScore() >= BotStrategy.winningScore)
        {
            containsWinningMove = true;
            return;
        }

        Map<Card, List<Move>> moveMap = matchSimulation.createMoveMap();

        if(moveMap.isEmpty())
        {
            return;
        }

        for (Card card : moveMap.keySet())
        {
            if(card.getClass().equals(LayMines.class)) {
                moveMap.put(card,strategy.layMinesFilter(moveMap.get(card), matchSimulation));
            }
            for (Move move : moveMap.get(card))
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());
                nextSimulation.executeMove(card, move);
                int childScore = node.getScore() + strategy.evaluateMove(move, matchSimulation, nextSimulation);
                child.setScore(childScore);
                if(childScore >= minimumScore && getNumberOfParents(child) < maxNumberOfSequentialMoves) {
                    buildTree(child, nextSimulation);
                }
            }
        }
    }

    private int getNumberOfParents(MoveTreeNode node) {
        int parents = 0;
        while(node.hasParent())
        {
            parents++;
            node = node.getParent();
        }
        return parents;
    }

    public int getTreeHeight(MoveTreeNode node)
    {
        int height = -1;
        if(node == null) {
            return height;
        }

        for(MoveTreeNode n : node.getChildren()){
            height = Math.max(height, getTreeHeight(n));
        }
        return height + 1;
    }


    public List<Move> findSmartestMoves()
    {
        findHighestScoreNode(root);
        List<Move> moveSequence = new ArrayList<>();
        MoveTreeNode node = highestScoreNode;

        if(node.getScore() < decisionThreshold)
        {
            return moveSequence;
        }

        do
        {
            moveSequence.add(node.getMove());
            node = node.getParent();
        } while (node.hasParent());

        moveSequence = reverseList(moveSequence);
        return moveSequence;
    }

    private List<Move> reverseList(List<Move> moveSequence) {
        List<Move> reversedList = new ArrayList<>();
        for (int i = moveSequence.size() - 1; i >= 0; i--) {
            reversedList.add(moveSequence.get(i));
        }
        return reversedList;
    }

    private void findHighestScoreNode(MoveTreeNode node)
    {
        if(node.getScore() > highestScoreNode.getScore())
        {
            highestScoreNode = node;
        }
        if(node.hasChildren())
        {
            for (MoveTreeNode child : node.getChildren()) {
                findHighestScoreNode(child);
            }
        }
    }

    public int getMaxNumberOfSequentialMoves() {
        return maxNumberOfSequentialMoves;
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

}
