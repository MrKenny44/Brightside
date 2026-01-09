package org.model.player.strategy.move_search.move_tree;

import org.model.board.Coordinate;
import org.model.moves.IncompleteMove;
import org.model.match.MatchSimulation;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.player.strategy.*;
import org.model.player.strategy.move_search.MoveSearch;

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
public class MoveTree implements MoveSearch
{

    transient MoveTreeNode root;
    transient MoveTreeNode highestScoreNode;

    // tree optimization parameters
    private final int minimumScore; /// min. Score damit der Tree einen weiteren Knoten erzeugt.
    private final int decisionThreshold; /// min. Score damit ein Move ausgespielt wird
    private final int maxNumberOfSequentialMoves; /// Maximale Anzahl an Moves die gespielt werden

    private boolean containsWinningMove = false;

    private final int timeoutSeconds;
    private volatile boolean timeout = false;

    private transient ScheduledExecutorService timerScheduler;
    private transient ScheduledFuture<?> timeoutFuture;


    public MoveTree(int maxNumberOfSequentialMoves,
                    int minimumScore, int decisionThreshold, int timeoutSeconds)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        this.minimumScore = minimumScore;
        this.decisionThreshold = decisionThreshold;
        this.timeoutSeconds = timeoutSeconds;
    }

    private void initRoot()
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.highestScoreNode = root;
    }

    @Override
    public BotEstimation optimalMoveSequence(BotStrategy baseStrategy,
                                             List<IncompleteMove> moveBase,
                                             MatchSimulation matchState)
    {
        initRoot();
        startTimer();
        buildTree(root, baseStrategy, moveBase, matchState);
        List<IncompleteMove> moveSequence = findSmartestMoves();
        int score = highestScoreNode.score();
        Coordinate endPosition = highestScoreNode.endPosition();
        return new BotEstimation(score, moveSequence, endPosition);
    }

	void startTimer()
    {
        timeout = false;
        timerScheduler = Executors.newSingleThreadScheduledExecutor();
        timeoutFuture = timerScheduler.schedule(() ->
        {
            timeout = true;
            timerScheduler.shutdown();
        }, timeoutSeconds, TimeUnit.SECONDS);
    }

    public MoveTreeNode getRoot()
    {
        return root;
    }


	void buildTree(MoveTreeNode node,
                   BotStrategy baseStrategy,
                   List<IncompleteMove> moveBase,
                   MatchSimulation matchSimulation
    )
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

            if(moveBase.isEmpty())
            {
                return;
            }

            moveBase.removeAll(baseStrategy.layMinesFilter(moveBase, matchSimulation));

            for(IncompleteMove move : moveBase)
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                node.addChild(child);
                MatchSimulation nextSimulation = new MatchSimulation();
                nextSimulation.createSimulation(matchSimulation.getSimulation());

                Move completeMove = MoveFactory
                    .produceMove(move.chosenCard().orElseThrow(), move.targets());

                nextSimulation.executeMove(move.chosenCard().orElseThrow(), completeMove);

                int childScore = node.score()
                    + baseStrategy.evaluateMove(completeMove, matchSimulation, nextSimulation);
                child.setScore(childScore);
                child.setEndPosition(nextSimulation.getCurrentPlayerPosition());

                int currHeight = getNumberOfParents(node);
                if(childScore >= currentMinScore(currHeight)
                    && currHeight < maxNumberOfSequentialMoves)
                {
                    buildTree(child, baseStrategy, nextSimulation.createCurrentlyExecutableMoves(),
                        nextSimulation);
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
}
