package org.model.board;

import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.ForwardMove;
import org.model.moves.Move;
import org.util.T2;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * <p>Repräsentiert jede Klasse, die Spielzüge auswerten kann, primär das {@link GameBoard}.</p>
 *
 * <p>Dieses Interface ist Teil des <strong>Decorator Patterns</strong>: Sowohl das
 * "normale" {@link GameBoard} als auch ein dekoriertes {@link TranscribingBoard} können hinter
 * diesem Interface stehen. So muss das {@link GameBoard} keine Belange des Transkripts enthalten,
 * sondern kann einfach mit einem {@link TranscribingBoard} dekoriert werden.</p>
 */
public interface Board
{
    int maxLane();

    int maxProgress();

    HashMap<Coordinate, Entity> boardLayout();

    T2<Coordinate, Ship> findShip(int playerID);

    Board makeMove(Move move, int playerID);

	T2<Board, Optional<Integer>> makeMoveWithWinners(Move move, int playerID);

    MoveResult canMakeMove(Move move, int playerID);

    Board placeEntity(Coordinate position, Entity placedEntity);

    Board driftMines();

    List<Integer> winners();

    void setBoardStatistics(BoardStatistics boardStatistics);

    Optional<BoardStatistics> boardStatistics();

	Optional<Ship> shipAt(Coordinate coordinate);

	String transcribe();

	Board removeShip(int playerID);

}
