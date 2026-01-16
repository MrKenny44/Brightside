package org.controller;

import org.model.moves.IncompleteMove;
import org.online.MatchProxy;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.*;

import static org.time.Stopwatch.time;

public class BotWorker implements AutoCloseable
{
	private final ExecutorService executor = Executors.newSingleThreadExecutor();
	private Optional<Future<List<IncompleteMove>>> selectedMoves = Optional.empty();

	public void startSelectingMoves(MatchProxy match)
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

	private List<IncompleteMove> selectComputerMoves(MatchProxy match)
	{
		var timedSelectedMoves = time(match::selectBotMoves);
		var calculatedMoves = timedSelectedMoves.result();

		var stats = match.boardStatistics();
		stats.setProcessingTime(match.currentTurnID(), (int) timedSelectedMoves.millis());
		stats.setExpectedNumberOfMoves(match.currentTurnID(), calculatedMoves.size());

		return calculatedMoves;
	}

	public void awaitNextResultAndDiscard()
	{
		while(isProcessing())
		{
			Thread.onSpinWait();
		}
		if(isDone())
		{
			takeResults();
		}
	}

	@Override
	public void close()
	{
		executor.close();
	}

}
