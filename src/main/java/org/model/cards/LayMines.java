package org.model.cards;

import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.moves.LayMinesMove;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public non-sealed class LayMines  implements Card
{

    private static final int MINES_RANGE = 4;

    @Override
    public List<Coordinate> possibleTargets(Board board,
											Coordinate playerPosition,
											int player)
    {
        //List<Coordinate> possibleTargets = new ArrayList<>();
		Set<Coordinate> possibleTargets = new HashSet<>();
        for(int i = 1; i < board.maxLane(); i++)
        {
            Coordinate possibleOne = new Coordinate(i, playerPosition.progress() + MINES_RANGE);
            for(int j = i+1; j <= board.maxLane(); j++)
            {
                Coordinate possibleTwo = new Coordinate(j, playerPosition.progress() + MINES_RANGE);
                LayMinesMove move = new LayMinesMove(new Coordinate[] {possibleOne, possibleTwo});
                if(board.canMakeMove(move, player).isValid())
                {
                    possibleTargets.add(possibleOne);
                    possibleTargets.add(possibleTwo);
                }
            }
        }
        return possibleTargets.stream().toList();
    }
}
