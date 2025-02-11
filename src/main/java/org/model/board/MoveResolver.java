package org.model.board;

import org.model.entities.Entity;
import org.model.moves.Move;

public interface MoveResolver
{
    public MoveResolver makeMove(Move move, int playerID);

    public MoveResult canMakeMove(Move move, int playerID);

    MoveResolver placeEntity(Coordinate position, Entity placedEntity);
}
