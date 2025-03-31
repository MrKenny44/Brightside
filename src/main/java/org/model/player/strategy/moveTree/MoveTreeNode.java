package org.model.player.strategy.moveTree;

import org.model.moves.Move;
import org.model.player.strategy.MatchSimulation;

import java.util.ArrayList;
import java.util.List;

public class MoveTreeNode {

    private MoveTreeNode parent;
    private List<MoveTreeNode> children;

    private MatchSimulation matchState;
    private Move move;
    private int score;

    public MoveTreeNode(MoveTreeNode parent, List<MoveTreeNode> children,
                        Move move, MatchSimulation matchState) {
        this.parent = parent;
        this.children = children;
        this.move = move;
        this.matchState = matchState;
    }

    public MoveTreeNode(MoveTreeNode parent, MatchSimulation matchState) {
        this.parent = parent;
        this.matchState = matchState;
    }

    public MoveTreeNode(MoveTreeNode parent) {
        this.parent = parent;
        this.children = new ArrayList<>();
    }

    public void addChild(MoveTreeNode child) {
        children.add(child);
    }

    public List<MoveTreeNode> getChildren() {
        return children;
    }

    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }

    public Move getMove() {
        return move;
    }

    public void setMove(Move move) {
        this.move = move;
    }

    public MoveTreeNode getParent() {
        return parent;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public String toString() {
        if (move == null) {
            return "empty";
        } else
            return move.getClass().getSimpleName();

    }





}
