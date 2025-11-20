package org.controller;

import org.model.match.Match;
import org.model.moves.IncompleteMove;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.*;

import static org.time.Stopwatch.time;

public class BotWorker
{
	private final ExecutorService executor = Executors.newSingleThreadExecutor();
	private Optional<Future<List<IncompleteMove>>> selectedMoves = Optional.empty();

	public void startSelectingMoves(Match match)
	{
		Callable<List<IncompleteMove>> taskToSelectMoves = () -> selectComputerMoves(match);
		selectedMoves = Optional.of(executor.submit(taskToSelectMoves));
	}

	public boolean isDone()
	{
		return selectedMoves.isPresent() && selectedMoves.get().isDone();
	}

	public boolean isProcessing()
	{
		return selectedMoves.isPresent() && !selectedMoves.get().isDone();
	}

	public List<IncompleteMove> takeResults()
	{
		try
		{
			var result = selectedMoves.get().get();
			selectedMoves = Optional.empty();
			return result;
		}
		catch(InterruptedException _)
		{
			Thread.currentThread().interrupt();
			return List.of();
		}
		catch(NoSuchElementException | ExecutionException e)
		{
			e.printStackTrace();
			return List.of();
		}
	}

	private List<IncompleteMove> selectComputerMoves(Match match)
	{
		var timedSelectedMoves = time(match::selectBotMoves);
		var calculatedMoves = timedSelectedMoves.result();

		var stats = match.boardStatistics();
		stats.collectProcessingTime(match.currentTurn(),
			timedSelectedMoves.millis());
		if(calculatedMoves.isEmpty())
		{
			stats.recordInactiveTurn(match.currentTurn());
		}

		return calculatedMoves;
	}
}
