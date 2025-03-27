package org.model.player.strategy.moveTree;

import org.model.moves.Move;

import java.util.List;

public class MoveTreeNode {

    private MoveTreeNode parent;
    private List<MoveTreeNode> children;

    private List<Move> moves;
    private int evaluation;

    public MoveTreeNode(MoveTreeNode parent, List<MoveTreeNode> children, List<Move> moves) {
        this.parent = parent;
        this.children = children;
        this.moves = moves;
    }

    public MoveTreeNode(MoveTreeNode parent, List<Move> moves) {
        this.parent = parent;
        this.moves = moves;
    }

    public List<Move> getMoves() {
        return moves;
    }

    public void setMoves(List<Move> moves) {
        this.moves = moves;
    }

    public MoveTreeNode getParent() {
        return parent;
    }

    public void setEvaluation(int evaluation) {
        this.evaluation = evaluation;
    }





}
