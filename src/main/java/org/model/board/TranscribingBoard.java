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
 * <p>TranscribingBoard repräsentiert ein Spielbrett, dessen Spielzüge in einem Transkript
 * festgehalten werden.</p>
 *
 * <p>Diese Klasse ist Teil des <strong>Decorator Patterns</strong>: Sowohl diese Klasse als auch
 * ein "normales" {@link GameBoard} können hinter dem Interface {@link Board} stehen. Das
 * TranscribingBoard enthält selbst einen {@link Board} und reicht alle Aufrufe nach dem
 * Transkribieren an diesen weiter. So muss das {@link GameBoard} keine Belange des Transkripts
 * enthalten, sondern kann einfach mit dieser Klasse dekoriert werden.</p>
 */
public class TranscribingBoard implements Board
{
	private final Board delegate;
	private final Transcript transcript;

	public TranscribingBoard(Board toDecorate)
	{
		this.delegate = toDecorate;
		this.transcript = new Transcript();
	}

	@Override
	public T2<Board, List<Integer>> makeMove(Move move, int playerID)
	{
		List<Integer> winners = List.of();

		if(delegate.canMakeMove(move, playerID).isValid())
		{
			winners = delegate.makeMove(move, playerID).e2();
			var addendum = winners.contains(playerID)
				? "Erreicht das Ziel."
				: "Landet auf: %s".formatted(delegate.findShip(playerID).e1().transcribe());

			transcript.appendLine(
					"Spieler %d: %s. %s".formatted(
							playerID,
							move.transcribe(),
							addendum));
		}

		return new T2<>(this, winners);
	}

	@Override
	public MoveResult canMakeMove(Move move, int playerID)
	{
		return delegate.canMakeMove(move, playerID);
	}

	@Override
	public Board placeEntity(Coordinate position, Entity placedEntity)
	{
		delegate.placeEntity(position, placedEntity);
		return this;
	}

	@Override
	public BoardStatistics boardStatistics()
	{
		return this.delegate.boardStatistics();
	}

	@Override
	public void setBoardStatistics(BoardStatistics boardStatistics)
	{
		delegate.setBoardStatistics(boardStatistics);
	}

	@Override
	public Optional<Ship> shipAt(Coordinate coordinate)
	{
		return delegate.shipAt(coordinate);
	}

	@Override
	public String transcribe()
	{
		return transcript.toString();
	}

	@Override
	public Board removeShip(int playerID)
	{
		transcript.appendLine("Spieler %s: verlässt das Spiel vorzeitig.".formatted(playerID));
		delegate.removeShip(playerID);
		return this;
	}

	@Override
	public boolean positionIsInBounds(Coordinate coordinate)
	{
		return delegate.positionIsInBounds(coordinate);
	}

	@Override
	public T2<Coordinate, Ship> findShip(int playerID)
	{
		return delegate.findShip(playerID);
	}

	@Override
	public Board driftMines()
	{
		delegate.driftMines();
		return this;
	}

	@Override
	public int maxLane()
	{
		return delegate.maxLane();
	}

	@Override
	public int maxProgress()
	{
		return delegate.maxProgress();
	}

	@Override
	public HashMap<Coordinate, Entity> boardLayout()
	{
		return delegate.boardLayout();
	}

}
