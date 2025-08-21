package org.model.player.strategy.moveTree;

import org.model.cards.Card;
import org.model.cards.LayMines;
import org.model.moves.Move;
import org.model.player.strategy.*;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MoveTree
{

    MoveTreeNode root;

    MoveTreeNode highestScoreNode;

    private BotStrategy strategy;

    // tree optimization parameters
    private int minimumScore = -10; /// min. Score damit der Tree einen weiteren Knoten erzeugt.
    private int decisionThreshold = 1; /// min. Score damit ein Move ausgespielt wird
    private int maxNumberOfSequentialMoves = 7; /// Maximale Anzahl an Moves die gespielt werden

    private boolean containsWinningMove = false;

    private boolean timeout = false;

    public MoveTree(MatchSimulation matchSimulation, BotStrategy botStrategy)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.strategy = botStrategy;
        startTimer(10);
        buildTree(root, matchSimulation);
    }

    public MoveTree(MatchSimulation matchSimulation,
                    BotStrategy botStrategy,
                    int maxNumberOfSequentialMoves)
    {
        init(botStrategy);
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        startTimer(10);
        buildTree(root, matchSimulation);
    }

    public MoveTree(MatchSimulation matchSimulation,
                    BotStrategy botStrategy,
                    int maxNumberOfSequentialMoves, int minimumScore)
    {
        init(botStrategy);
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        this.minimumScore = minimumScore;
        startTimer(10);
        buildTree(root, matchSimulation);
    }

    public MoveTree(MatchSimulation matchSimulation,
                    BotStrategy botStrategy,
                    int maxNumberOfSequentialMoves, int minimumScore, int decisionThreshold)
    {
        init(botStrategy);
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        this.minimumScore = minimumScore;
        this.decisionThreshold = decisionThreshold;
        startTimer(10);
        buildTree(root, matchSimulation);
    }

    private void init(BotStrategy botStrategy)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.strategy = botStrategy;
    }

    public void startTimer(int delay)
    {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.schedule(() ->
        {
            timeout = true;
            scheduler.shutdown();
        }, delay, TimeUnit.SECONDS);
    }

    public MoveTreeNode getRoot()
    {
        return root;
    }


    public void buildTree(MoveTreeNode node, MatchSimulation matchSimulation)
    {
        if(!timeout)
        {
            if(containsWinningMove)
            {
                return;
            }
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
                    int childScore = node.getScore()
                            + strategy.evaluateMove(move, matchSimulation, nextSimulation);
                    child.setScore(childScore);
                    int currHeight = getNumberOfParents(node);
                    if(childScore >= currentMinScore(currHeight)
                            && currHeight < maxNumberOfSequentialMoves)
                    {
                        buildTree(child, nextSimulation);
                    }
                }
            }
        }


    }

    private int currentMinScore(int currentHeight)
    {
        return (minimumScore + (currentHeight * currentHeight/2));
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
