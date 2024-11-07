package org.model;

import org.model.Cards.Card;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public class Board
{

    final int length;
    final int width;

    final HashMap<Coordinate, Entity> boardLayout = new HashMap<>();


    private Board(int length, int width)
    {
        this.length = length;
        this.width = width;
    }

    Board()
    {
        this(10, 5);
    }

    public HashMap<Coordinate, Entity> boardLayout()
    {
        return (HashMap<Coordinate, Entity>) this.boardLayout().clone();
    }

    private Optional<Entity> at(Coordinate coordinate)
    {
        return null;
    }

    private Board afterPlaying(int playerID, Card Card)
    {
        return null;
    }

    private Board afterMoving(int playerID, Coordinate coordinate)
    {
        return null;
    }

    private Board afterLayingMines(int playerID, List<Coordinate> coordinates)
    {
        return null;
    }
}
