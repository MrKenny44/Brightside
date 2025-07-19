package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.moves.LayMinesMove;

import java.util.ArrayList;
import java.util.List;

public non-sealed class LayMines  implements Card
{

    private final int minesRange = 4;

    @Override
    public List<Coordinate> possibleTargets(MoveResolver board,
                                            Coordinate playerPosition,
                                            int player)
    {
        List<Coordinate> possibleTargets = new ArrayList<>();
        for(int i = 1; i < board.maxLane(); i++)
        {
            Coordinate possibleOne = new Coordinate(i, playerPosition.progress() + minesRange);
            for(int j = i+1; j <= board.maxLane(); j++)
            {
                Coordinate possibleTwo = new Coordinate(j, playerPosition.progress() + minesRange);
                LayMinesMove move = new LayMinesMove(new Coordinate[] {possibleOne, possibleTwo});
                if(board.canMakeMove(move, player).isValid())
                {
                    possibleTargets.add(possibleOne);
                    possibleTargets.add(possibleTwo);
                }
            }
        }
        return possibleTargets;
    }
}
