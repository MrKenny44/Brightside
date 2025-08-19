package org.model.board;

import org.model.board.stats.BoardStatistics;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.Move;
import org.util.T2;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * <p>Repräsentiert jede Klasse, die Spielzüge auswerten kann, primär das {@link Board}.</p>
 *
 * <p>Dieses Interface ist Teil des <strong>Decorator Patterns</strong>: Sowohl das
 * "normale" {@link Board} als auch ein dekoriertes {@link TranscribingBoard} können hinter
 * diesem Interface stehen. So muss das {@link Board}bkeine Belange des Transpripts enthalten,
 * sondern kann einfach mit einem {@link TranscribingBoard}bdekoriert werden.</p>
 */
public interface MoveResolver
{
    int maxLane();

    int maxProgress();

    HashMap<Coordinate, Entity> boardLayout();

    T2<Coordinate, Ship> findShip(int playerID);

    MoveResolver makeMove(Move move, int playerID);

    MoveResult canMakeMove(Move move, int playerID);

    MoveResolver placeEntity(Coordinate position, Entity placedEntity);

    MoveResolver driftMines();

    List<Integer> winners();

    void setBoardStatistics(BoardStatistics boardStatistics);

    BoardStatistics boardStatistics();

	Optional<Ship> shipAt(Coordinate coordinate);
}
