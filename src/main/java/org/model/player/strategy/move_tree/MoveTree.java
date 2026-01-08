package org.model.player.strategy.move_tree;

import org.model.board.Coordinate;
import org.model.moves.IncompleteMove;
import org.model.match.MatchSimulation;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.player.strategy.*;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Der MoveTree enthält einen optimierten Baum, der alle (sinnvollen) Zugkombinationen durchläuft
 * und diese anhand einer angegebenen Strategie evaluiert. Anschließend kann der Strang bis zum
 * bestbewerteten Zug verwendet werden, um einen (für die Strategie) optimalen Spielzug auszuführen.
 */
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
        this.root.setEndPosition(new Coordinate(-1,-1));
        this.highestScoreNode = root;
        this.strategy = botStrategy;
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        this.minimumScore = minimumScore;
        this.decisionThreshold = decisionThreshold;
        moveFactory = new MoveFactory();
    }

	void startTimer(int delay)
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


	void buildTree(MoveTreeNode node, MatchSimulation matchSimulation)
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

            List<IncompleteMove> moveComponents = matchSimulation.createBotMoveComponentsList();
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

                Move completeMove = moveFactory
                    .produceMove(move.chosenCard().orElseThrow(), move.targets());

                nextSimulation.executeMove(move.chosenCard().orElseThrow(), completeMove);

                int childScore = node.score()
                    + strategy.evaluateMove(completeMove, matchSimulation, nextSimulation);
                child.setScore(childScore);
                child.setEndPosition(nextSimulation.getCurrentPlayerPosition());

                int currHeight = getNumberOfParents(node);
                if(childScore >= currentMinScore(currHeight)
                    && currHeight < maxNumberOfSequentialMoves)
                {
                    buildTree(child, nextSimulation);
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
            node = node.parent();
        }
        return parents;
    }

	int getTreeHeight(MoveTreeNode node)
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


	/**
	 * Durchsucht den MoveTree nach dem {@link MoveTreeNode} mit dem höchsten Score, um die beste
	 * Folge an Zügen zu ermitteln.
	 * @return Liste an Zugkomponenten zur Durchführung der "besten" Züge.
	 */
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

    int maxNumberOfSequentialMoves()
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

    public MoveTreeNode highestScoreNode()
    {
        return highestScoreNode;
    }

}
