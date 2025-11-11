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
		return selectedMoves.isPresent();
	}

	public List<IncompleteMove> takeResults()
	{
		try
		{
			var result = selectedMoves.get().get();
			selectedMoves = Optional.empty();
			return result;
		}
		catch(NoSuchElementException | InterruptedException | ExecutionException _)
		{
			return List.of();
		}
	}

	private List<IncompleteMove> selectComputerMoves(Match match)
	{
		var timedSelectedMoves = time(match::selectBotMoves);
		var selectedMoves = timedSelectedMoves.result();
		var stats = match.boardStatistics();

		if(stats.isPresent())
		{
			stats.get().collectProcessingTime(match.currentTurn(),
				timedSelectedMoves.millis());
			if(selectedMoves.isEmpty())
			{
				stats.get().recordInactiveTurn(match.currentTurn());
			}
		}

		return selectedMoves;
	}
}
