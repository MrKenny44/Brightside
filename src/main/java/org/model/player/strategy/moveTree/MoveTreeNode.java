package org.model.player.strategy.moveTree;

import org.controller.IncompleteMove;
import org.model.cards.Card;
import org.model.moves.Move;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MoveTreeNode
{

    private MoveTreeNode parent;
    private List<MoveTreeNode> children;

    private Card card;
    //private Move move;
    private int score;

    private IncompleteMove move;


    public MoveTreeNode(MoveTreeNode parent)
    {
        this.parent = parent;
        this.children = new ArrayList<>();
    }

    public void addChild(MoveTreeNode child)
    {
        children.add(child);
    }

    public List<MoveTreeNode> children()
    {
        return children;
    }

    public boolean hasChildren()
    {
        return  !children.isEmpty();
    }

    public IncompleteMove move()
    {
        return move;
    }

    public void setMove(IncompleteMove move)
    {
        this.move = move;
    }

    public MoveTreeNode parent()
    {
        return parent;
    }

    public boolean hasParent()
    {
        return parent != null;
    }

    public void setScore(int score)
    {
        this.score = score;
    }

    public int score()
    {
        return score;
    }

    public void setCard(Card card)
    {
        this.card = card;
    }

    public Card card()
    {
        return card;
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
