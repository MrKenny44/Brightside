package org.model.player.strategy.move_search.move_tree;

import org.model.board.Coordinate;
import org.model.moves.IncompleteMove;
import org.model.match.MatchSimulation;
import org.model.moves.Move;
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

    private transient MoveTreeNode root;

    // tree optimization parameters
    private final int minimumScore; // min. Score damit der Tree einen weiteren Knoten erzeugt.
    private final double adaptiveMinScoreFactor; // Multiplikator des adaptiven Mindestscores.
    private final int decisionThreshold; // min. Score damit ein Move ausgespielt wird
    private final int maxNumberOfSequentialMoves; // Maximale Anzahl an Moves die gespielt werden

    private boolean containsWinningMove = false;

    private final int timeoutSeconds;
    private volatile boolean timeout = false;

    private transient ScheduledExecutorService timerScheduler;
    private transient ScheduledFuture<?> timeoutFuture;


    public MoveTree(int maxNumberOfSequentialMoves,
                    int minimumScore, double adaptiveMinScoreFactor,
                    int decisionThreshold, int timeoutSeconds)
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
        this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
        this.minimumScore = minimumScore;
        this.adaptiveMinScoreFactor = adaptiveMinScoreFactor;
        this.decisionThreshold = decisionThreshold;
        this.timeoutSeconds = timeoutSeconds;
    }

    private void initRoot()
    {
        this.root = new MoveTreeNode(null);
        this.root.setScore(0);
    }

    @Override
    public BotEstimation optimalMoveSequence(BotStrategy baseStrategy,
                                             List<IncompleteMove> moveBase,
                                             MatchSimulation matchState)
    {
        initRoot();
        containsWinningMove = false;
        startTimer();
        buildTree(root, baseStrategy, moveBase, matchState);
        shutDownTimeoutIfActive();
        MoveTreeNode highestScoreNode = findHighestScoreNode(root);
        List<IncompleteMove> moveSequence = moveSequenceTo(highestScoreNode);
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

    public MoveTreeNode root()
    {
        return root;
    }


	void buildTree(MoveTreeNode node,
                   BotStrategy baseStrategy,
                   List<IncompleteMove> moveBase,
                   MatchSimulation simulatedState
    )
    {
        if(!timeout)
        {
            if(containsWinningMove)
            {
                return;
            }

            if(moveBase.isEmpty())
            {
                return;
            }

            moveBase = baseStrategy.pruneMoves(moveBase, simulatedState);

            for(IncompleteMove move : moveBase)
            {
                MoveTreeNode child = new MoveTreeNode(node);
                child.setMove(move);
                node.addChild(child);
                MatchSimulation nextSimulation = simulateState(simulatedState.clonedMatch());

                Move completeMove = createCompleteMove(move);

                nextSimulation.executeMove(move.chosenCard().orElseThrow(), completeMove);

                Score moveScore = baseStrategy
                    .evaluateMove(completeMove, simulatedState, nextSimulation);
                int childScore = moveScore.score() >= Score.MAX
                    ? moveScore.score()
                    : node.score() + moveScore.score();
                child.setScore(childScore);
                child.setEndPosition(nextSimulation.currentPlayerPosition());

                if(childScore >= Score.MAX)
                {
                    containsWinningMove = true;
                    return;
                }

                int depth = numberOfParents(node);
                if(childScore >= toleratedMinScoreBasedOnDepth(depth)
                    && depth < maxNumberOfSequentialMoves)
                {
                    buildTree(child, baseStrategy, nextSimulation.createCurrentlyExecutableMoves(),
                        nextSimulation);
                }
            }
        }
    }

    private int toleratedMinScoreBasedOnDepth(int depth)
    {
        return (int) (minimumScore + ((double) (depth * depth) /2) * adaptiveMinScoreFactor);
    }



    private int numberOfParents(MoveTreeNode node)
    {
        int parents = 0;
        while(node.hasParent())
        {
            parents++;
            node = node.parent();
        }
        return parents;
    }

	int treeHeight(MoveTreeNode node)
    {
        int height = -1;
        if(node == null)
        {
            return height;
        }

        for(MoveTreeNode n : node.children())
        {
            height = Math.max(height, treeHeight(n));
        }
        return height + 1;
    }

    private List<IncompleteMove> moveSequenceTo(MoveTreeNode highestScoreNode)
    {
        List<IncompleteMove> moveSequence = new LinkedList<>();
        if(highestScoreNode.score() >= decisionThreshold)
        {
            MoveTreeNode node = highestScoreNode;
            do
            {
                moveSequence.addFirst(node.move());
                node = node.parent();
            }
            while (node.hasParent());
        }
        return moveSequence;
    }

    private MoveTreeNode findHighestScoreNode(MoveTreeNode root)
    {
        if (root == null)
        {
            throw new IllegalStateException("root is null");
        }

        MoveTreeNode bestNode = root;
        Deque<MoveTreeNode> stack = new ArrayDeque<>();
        stack.push(root);

        while (!stack.isEmpty())
        {
            MoveTreeNode node = stack.pop();

            if (node.score() > bestNode.score())
            {
                bestNode = node;
            }

            for (MoveTreeNode child : node.children())
            {
                stack.push(child);
            }
        }

        return bestNode;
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
