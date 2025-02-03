package org.model;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.moves.Move;

public interface MoveResolver
{
    public MoveResolver makeMove(Move move, int playerID);

    public MoveResult canMoveShip(int playerID, Direction[] movements);

    public MoveResolver moveShip(int playerID, Direction[] movements);

    public MoveResolver moveShip(int playerID, Direction direction);

    public MoveResult canSteerShip(int id, Coordinate target);

    public MoveResolver steerShip(int id, Coordinate target);

    public MoveResult canShoot(int id, Direction direction);

    public MoveResolver shoot(int id, Direction direction);

    public MoveResult canLayMine(int id, Coordinate target);

    public MoveResult canLayMines(int id, Coordinate[] targets);

    public MoveResolver layMines(int id, Coordinate[] targets);

    public MoveResult canManeuverShip(int id, Coordinate target);

    public MoveResolver maneuverShip(int id, Coordinate target);

    public MoveResult canRam(int id, Coordinate target);

    public MoveResolver ram(int id, Coordinate target);

    public MoveResult canHook(int id, Coordinate target);

    public MoveResolver hook(int id, Coordinate target);
}
