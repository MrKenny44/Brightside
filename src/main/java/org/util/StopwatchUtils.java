package org.util;

import java.util.function.Supplier;

public class StopwatchUtils
{

	public record TimedResult<T>(T result, long nanos)
	{
		public long millis()
		{
			return nanos / 1_000_000;
		}
	}

	public static <T> TimedResult<T> time(Supplier<T> supplier)
	{
		long start = System.nanoTime();
		T result = supplier.get();
		long end = System.nanoTime();
		return new TimedResult<>(result, end - start);
	}

	public static TimedResult<Void> time(Runnable runnable)
	{
		long start = System.nanoTime();
		runnable.run();
		long end = System.nanoTime();
		return new TimedResult<>(null, end - start);
	}

}
