package org.model.player.strategy;

public class Score
{
	private static final int MAX = 1000;
	private static final int MIN = -1000;

	private static final int INCREMENT = 1;
	private static final int STEP = 5;

	private int score = 0;

	Score win()
	{
		score = MAX;
		return this;
	}

	Score loss()
	{
		score = MIN;
		return this;
	}

	public void decrement()
	{
		score -= INCREMENT;
	}

	public void increment()
	{
		score += INCREMENT;
	}

	public void addStep()
	{
		score += STEP;
	}

	public void subtractStep()
	{
		score -= STEP;
	}

	public int score()
	{
		return score;
	}








}
