package org.model.player.strategy;

public class Score
{
	public static final int MAX = 1000;
	public static final int MIN = -1000;

	private static final int MAX_VAL = 10;

	private static final int INCREMENT = 1;
	private static final int STEP = 5;

	private int score;

	public Score()
	{
		this.score = 0;
	}

	private Score(int score)
	{
		this.score = score;
	}

	static Score win()
	{
		return new Score(MAX);
	}

	static Score loss()
	{
		return new Score(MIN);
	}

	public void add(Score other)
	{
		this.score += other.score;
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

	public void addValue(int value)
	{
		int clamped = Math.clamp(value, 0, MAX_VAL);
		score += clamped;
	}

	public void subtractValue(int value)
	{
		int clamped = Math.clamp(value, 0, MAX_VAL);
		score -= clamped;
	}


	public int score()
	{
		return score;
	}

}
