package org.model.player.strategy.moveTree;

import org.controller.IncompleteMove;
import org.model.match.MatchSimulation;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.player.strategy.*;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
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

    private volatile boolean timeout = false;

    private ScheduledExecutorService timerScheduler;
    private ScheduledFuture<?> timeoutFuture;

    MoveFactory moveFactory;

    public MoveTree(BotStrategy botStrategy, int maxNumberOfSequentialMoves,
                    int minimumScore, int decisionThreshold)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.strategy = botStrategy;
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        this.minimumScore = minimumScore;
        this.decisionThreshold = decisionThreshold;
        moveFactory = new MoveFactory();
    }

    public void startTimer(int delay)
    {
        timeout = false;
        timerScheduler = Executors.newSingleThreadScheduledExecutor();
        timeoutFuture = timerScheduler.schedule(() ->
        {
            timeout = true;
            timerScheduler.shutdown();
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
            if(node.score() >= HeuristicEvaluation.winningScore)
            {
                containsWinningMove = true;
                return;
            }

            //Map<Card, List<Move>> moveMap = matchSimulation.createMoveMap();
            List<IncompleteMove> moveComponents = matchSimulation.createMoveComponentsList();
            if(moveComponents.isEmpty())
            {
                return;
            }

            moveComponents.removeAll(strategy.layMinesFilter(moveComponents, matchSimulation));

            for(IncompleteMove move : moveComponents)
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());
                //nextSimulation.executeMove(move.chosenCard().orElseThrow(), move.targets());



                Move completeMove = moveFactory
                    .produceMove(move.chosenCard().orElseThrow(), move.targets());

                nextSimulation.executeMove(move.chosenCard().orElseThrow(), completeMove);

                int childScore = node.score()
                    + strategy.evaluateMove(completeMove, matchSimulation, nextSimulation);
                child.setScore(childScore);
                int currHeight = getNumberOfParents(node);
                if(childScore >= currentMinScore(currHeight)
                    && currHeight < maxNumberOfSequentialMoves)
                {
                    buildTree(child, nextSimulation);
                }
            }
            /*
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
            }*/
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
            node = node.parent();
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

        for(MoveTreeNode n : node.children())
        {
            height = Math.max(height, getTreeHeight(n));
        }
        return height + 1;
    }


    public List<IncompleteMove> findSmartestMoves()
    {
        shutDownTimeoutIfActive();


        findHighestScoreNode(root);
        List<IncompleteMove> moveSequence = new ArrayList<>();
        MoveTreeNode node = highestScoreNode;

        if(node.score() >= decisionThreshold)
        {
            do
            {
                moveSequence.addFirst(node.move());
                node = node.parent();
            }
            while (node.hasParent());
        }
        return moveSequence;
    }

    private void findHighestScoreNode(MoveTreeNode node)
    {
        if(node.score() > highestScoreNode.score())
        {
            highestScoreNode = node;
        }
        if(node.hasChildren())
        {
            for (MoveTreeNode child : node.children())
            {
                findHighestScoreNode(child);
            }
        }
    }

    public int maxNumberOfSequentialMoves()
    {
        return maxNumberOfSequentialMoves;
    }

    public void printTree(MoveTreeNode node, String prefix)
    {
        if (node == null)
        {
            return;
        }

        if (node.parent() == null)
        {
            System.out.println("ROOOT");
        }
        else
        {
            System.out.println(prefix + "└─ " + node);
        }

        for (MoveTreeNode child : node.children())
        {
            printTree(child, prefix + "   ");
        }
    }

    void shutDownTimeoutIfActive()
    {
        if (timeoutFuture != null && !timeoutFuture.isDone())
        {
            timeoutFuture.cancel(false);
        }
        if (timerScheduler != null && !timerScheduler.isShutdown())
        {
            timerScheduler.shutdown();
        }
    }

}
