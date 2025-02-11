package org.model.board;

import org.model.moves.Move;

public interface MoveResolver
{
    public MoveResolver makeMove(Move move, int playerID);
}
