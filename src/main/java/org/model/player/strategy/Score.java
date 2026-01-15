package org.model.player.strategy;

public class Score
{
	public static final int MAX = 1_000_000;
	public static final int MIN = -1_000_000;

	private static final int INFLUENCE_RANGE = 100;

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

	public void addDefault()
	{
		score += STEP;
	}

	public void subtractDefault()
	{
		score -= STEP;
	}

	/**
	 * add or subtract score by specified value
	 * @param value score influence, must be in range of +/-{@value Score#INFLUENCE_RANGE}
	 */
	public void influenceScoreBy(int value)
	{
		int clamped = Math.clamp(value, -INFLUENCE_RANGE, INFLUENCE_RANGE);
		score += clamped;
	}


	public int score()
	{
		return score;
	}

}
