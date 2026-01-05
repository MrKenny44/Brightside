package org.time;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

public class Timer
{
	private final Clock clock;
	private final Duration duration;
	private Instant startingTime;

	public Timer(Clock clock, Duration duration)
	{
		this.clock = clock;
		this.duration = duration;
		this.startingTime = clock.instant();
	}

	public boolean isOver()
	{
		return Duration.between(startingTime, clock.instant()).compareTo(duration) >= 0;
	}

	public void restart()
	{
		this.startingTime = clock.instant();
	}
}
