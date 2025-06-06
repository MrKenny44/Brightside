package org.model.player.strategy.moveTree;

import org.model.cards.Card;
import org.model.moves.Move;

import java.util.ArrayList;
import java.util.List;

public class MoveTreeNode
{

    private MoveTreeNode parent;
    private List<MoveTreeNode> children;

    private Card card;
    private Move move;
    private int score;


    public MoveTreeNode(MoveTreeNode parent)
    {
        this.parent = parent;
        this.children = new ArrayList<>();
    }

    public void addChild(MoveTreeNode child)
    {
        children.add(child);
    }

    public List<MoveTreeNode> getChildren()
    {
        return children;
    }

    public boolean hasChildren()
    {
        return  !children.isEmpty();
    }

    public Move getMove()
    {
        return move;
    }

    public void setMove(Move move)
    {
        this.move = move;
    }

    public MoveTreeNode getParent()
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

    public int getScore()
    {
        return score;
    }

    public void setCard(Card card)
    {
        this.card = card;
    }

    public Card getCard()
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
            return move.getClass().getSimpleName() + " " + score;
        }


    }



}
