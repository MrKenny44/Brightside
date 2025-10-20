package org.controller;

import org.model.match.Match;
import org.model.moves.IncompleteMove;
import org.online.MatchProxy;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.*;

import static org.time.Stopwatch.time;

public class BotWorker
{
	private final ExecutorService executor = Executors.newSingleThreadExecutor();
	private Optional<Future<List<IncompleteMove>>> selectedMoves = Optional.empty();

	public void startSelectingMoves(MatchProxy matchProxy)
	{
		Callable<List<IncompleteMove>> taskToSelectMoves = () -> selectComputerMoves(matchProxy);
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

	private List<IncompleteMove> selectComputerMoves(MatchProxy matchProxy)
	{
		var timedSelectedMoves = time(matchProxy::selectBotMoves);
		var selectedMoves = timedSelectedMoves.result();
		var stats = matchProxy.boardStatistics();

		if(stats.isPresent())
		{
			stats.get().collectProcessingTime(matchProxy.currentTurn(),
				timedSelectedMoves.millis());
			if(selectedMoves.isEmpty())
			{
				stats.get().recordInactiveTurn(matchProxy.currentTurn());
			}
		}

		return selectedMoves;
	}
}
