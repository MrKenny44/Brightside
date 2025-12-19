package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.moves.IncompleteMove;

import java.util.List;
import java.util.Optional;

/**
 *
 * @param score Ermittelter Score der Move-Sequenz (Performance des Verhaltens)
 * @param moveSequence Liste an Move-Komponenten zur Ausspielung auf dem Match
 * @param estimatedEndPosition Geplante Endposition aus der Move-Sequenz
 */
public record BotEstimation(
	Optional<Integer> score,
	List<IncompleteMove> moveSequence,
	Optional<Coordinate> estimatedEndPosition)
{
	public BotEstimation(List<IncompleteMove> moveSequence)
	{
		this(Optional.of(0), moveSequence, Optional.empty());
	}

	public BotEstimation(int score, List<IncompleteMove> moveSequence)
	{
		this(Optional.of(score), moveSequence, Optional.empty());
	}

	public BotEstimation(int score,
						 List<IncompleteMove> moveSequence,
						 Coordinate estimatedEndPosition)
	{
		this(Optional.of(score), moveSequence, Optional.ofNullable(estimatedEndPosition));
	}
}
