package org.model.player.strategy.move_tree;

import org.model.board.Coordinate;
import org.model.moves.IncompleteMove;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Diese Klasse repräsentiert einen Knoten im {@link MoveTree}.
 */
public class MoveTreeNode
{

    private final MoveTreeNode parent;
    private final List<MoveTreeNode> children;

    private IncompleteMove move;
    private int score;
    private Coordinate endPosition;

	MoveTreeNode(MoveTreeNode parent)
    {
        this.parent = parent;
        this.children = new ArrayList<>();
    }

	void addChild(MoveTreeNode child)
    {
        children.add(child);
    }

	List<MoveTreeNode> children()
    {
        return children;
    }

	boolean hasChildren()
    {
        return  !children.isEmpty();
    }

	IncompleteMove move()
    {
        return move;
    }

	void setMove(IncompleteMove move)
    {
        this.move = move;
    }

	MoveTreeNode parent()
    {
        return parent;
    }

	boolean hasParent()
    {
        return parent != null;
    }

	void setScore(int score)
    {
        this.score = score;
    }

	public int score()
    {
        return score;
    }

    void setEndPosition(Coordinate position)
    {
        this.endPosition = position;
    }

    public Coordinate endPosition()
    {
        return endPosition;
    }

    @Override
    public String toString()
    {
        if (move == null)
        {
            return "empty";
        }
        else
        {
            return move.chosenCard().get().getClass().getSimpleName() + "\n"
                + Arrays.toString(move.targets()) + "\n"
                + score;
        }

    }

}
