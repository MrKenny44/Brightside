package org.model.player.strategy.moveTree;

import org.model.cards.Card;
import org.model.cards.LayMines;
import org.model.moves.Move;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.CardMoveRelation;
import org.model.player.strategy.HeuristicEvaluation;
import org.model.player.strategy.MatchSimulation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoveTree
{

    MoveTreeNode root;

    MoveTreeNode highestScoreNode;

    BotStrategy strategy;

    // tree optimization parameters
    private final int minimumScore = -10;
    public final int decisionThreshold = 1;
    private int maxNumberOfSequentialMoves = 7;
    private final int maxNumberOfMoves = 12;
    private final int maxNumberOfNodes = 30000;

    boolean containsWinningMove = false;
    public int currentNumberOfNodes = 0;

    //Map<Card, List<Move>> moveMap;


    public MoveTree(MatchSimulation matchSimulation, BotStrategy botStrategy)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.strategy = botStrategy;
        buildTree(root, matchSimulation);
    }

    public MoveTree(MatchSimulation matchSimulation,
                    BotStrategy botStrategy,
                    int maxNumberOfSequentialMoves)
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
        currentNumberOfNodes++;
        System.out.println("wieviel " + currentNumberOfNodes);
        System.out.println("höhe " + getTreeHeight(root));


        if(node.hasParent())
        {
            System.out.println("childs " + node.getParent().getChildren().size());
            if(containsWinningMove || node.getParent().getChildren().size() >= 6)
            {
                return;
            }
        }


        /* old:

        currentNumberOfNodes++;
        if(containsWinningMove)
            {
                return;
            }
         */

        if(node.getScore() >= HeuristicEvaluation.winningScore)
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
            if(card.getClass().equals(LayMines.class))
            {
                moveMap.put(card,strategy.layMinesFilter(moveMap.get(card), matchSimulation));
            }
            for (Move move : moveMap.get(card))
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                child.setCard(card);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());
                nextSimulation.executeMove(card, move);
                int childScore = node.getScore() + strategy.evaluateMove(move,
                        matchSimulation, nextSimulation);
                child.setScore(childScore);
                if(childScore >= minimumScore
                        && getNumberOfParents(child) < maxNumberOfSequentialMoves)
                {
                    buildTree(child, nextSimulation);
                }
            }
        }
        /*if(totalMoveAmount(moveMap) <= maxNumberOfMoves)
        {
            createRegularTree(node, matchSimulation);
        }
        else
        {
            createOptimizedTree(node, matchSimulation);
        }*/


    }
/*
    private void createOptimizedTree(MoveTreeNode node, MatchSimulation matchSimulation)
    {
        for (Card card : moveMap.keySet())
        {
            if(card.getClass().equals(LayMines.class))
            {
                moveMap.put(card,strategy.layMinesFilter(moveMap.get(card), matchSimulation));
            }
            for (Move move : moveMap.get(card))
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                child.setCard(card);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());
                nextSimulation.executeMove(card, move);
                int childScore = node.getScore() + strategy.evaluateMove(move,
                        matchSimulation, nextSimulation);
                child.setScore(childScore);
                if(childScore >= minimumScore
                        && getNumberOfParents(child) < maxNumberOfSequentialMoves)
                {
                    buildTree(child, nextSimulation);
                }
            }
        }
    }

    private void createRegularTree(MoveTreeNode node, MatchSimulation matchSimulation)
    {
        for (Card card : moveMap.keySet())
        {
            if(card.getClass().equals(LayMines.class))
            {
                moveMap.put(card,strategy.layMinesFilter(moveMap.get(card), matchSimulation));
            }
            for (Move move : moveMap.get(card))
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                child.setCard(card);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());
                nextSimulation.executeMove(card, move);
                int childScore = node.getScore() + strategy.evaluateMove(move,
                        matchSimulation, nextSimulation);
                child.setScore(childScore);
                if(childScore >= minimumScore
                        && getNumberOfParents(child) < maxNumberOfSequentialMoves)
                {
                    buildTree(child, nextSimulation);
                }
            }
        }
    }*/

    private int totalMoveAmount(Map<Card, List<Move>> moveMap)
    {
        int amount = 0;
        for (Card c : moveMap.keySet())
        {
            amount += moveMap.get(c).size();
        }
        return amount;
    }

    private int getNumberOfParents(MoveTreeNode node)
    {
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
        if(node == null)
        {
            return height;
        }

        for(MoveTreeNode n : node.getChildren())
        {
            height = Math.max(height, getTreeHeight(n));
        }
        return height + 1;
    }


    public List<CardMoveRelation> findSmartestMoves()
    {
        findHighestScoreNode(root);
        List<CardMoveRelation> moveSequence = new ArrayList<>();
        MoveTreeNode node = highestScoreNode;

        if(node.getScore() >= decisionThreshold)
        {
            do
            {
                CardMoveRelation cardMoveRelation
                    = new CardMoveRelation(node.getCard(), node.getMove());
                moveSequence.addFirst(cardMoveRelation);
                node = node.getParent();
            }
            while (node.hasParent());
        }
        return moveSequence;
    }

    private void findHighestScoreNode(MoveTreeNode node)
    {
        if(node.getScore() > highestScoreNode.getScore())
        {
            highestScoreNode = node;
        }
        if(node.hasChildren())
        {
            for (MoveTreeNode child : node.getChildren())
            {
                findHighestScoreNode(child);
            }
        }
    }

    public int getMaxNumberOfSequentialMoves()
    {
        return maxNumberOfSequentialMoves;
    }

    public void printTree(MoveTreeNode node, String prefix)
    {
        if (node == null)
        {
            return;
        }

        if (node.getParent() == null)
        {
            System.out.println("ROOOT");
        }
        else
        {
            System.out.println(prefix + "└─ " + node);
        }

        for (MoveTreeNode child : node.getChildren())
        {
            printTree(child, prefix + "   ");
        }
    }

}
