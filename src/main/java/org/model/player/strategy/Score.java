package org.model.player.strategy;

/**
 * Dient als Bewertungszahl für evaluierte CPU-Spielzüge.
 * Ein Score befindet sich dabei immer im Bereich
 * <p>{@value Score#MIN} < Score < {@value Score#MAX},</p>
 * sodass lediglich eine Lose-Situation das Minimum von {@value Score#MIN} und eine
 * Win-Situation das Maximum von {@value Score#MAX} erreichen kann.
 *
 */
public class Score
{
	public static final int MAX = 1_000_000;
	public static final int MIN = -1_000_000;

	private static final int MAX_SINGLE_INFLUENCE = 100;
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

	/**
	 * add other score onto this score
	 * @param other another score object
	 */
	public void add(Score other)
	{
		this.score += other.score;
		this.score = Math.min(this.score, MAX - 1);
	}

	/**
	 * decrements score, use for minimal negative impact on score
	 */
	public void decrement()
	{
		score -= INCREMENT;
		this.score = Math.max(this.score, MIN + 1);
	}

	/**
	 * increments score, use for minimal positive impact on score
	 */
	public void increment()
	{
		score += INCREMENT;
		this.score = Math.min(this.score, MAX - 1);
	}

	/**
	 * increase score by default step of {@value Score#STEP}
	 */
	public void rewardDefault()
	{
		score += STEP;
		this.score = Math.min(this.score, MAX - 1);
	}

	/**
	 * decrease score by default step of {@value Score#STEP}
	 */
	public void penalizeDefault()
	{
		score -= STEP;
		this.score = Math.max(this.score, MIN + 1);
	}

	/**
	 * add or subtract score by specified value
	 * @param value score influence, must be in range of +/-{@value Score#MAX_SINGLE_INFLUENCE}
	 */
	public void influenceScoreBy(int value)
	{
		int clamped = Math.clamp(value, -MAX_SINGLE_INFLUENCE, MAX_SINGLE_INFLUENCE);
		score += clamped;
		score = Math.clamp(score, MIN + 1, MAX - 1);
	}

	/**
	 * subtract score by specified value
	 * @param value score influence, must be in range of [0 ; {@value Score#MAX_SINGLE_INFLUENCE}]
	 */
	public void penalizeBy(int value)
	{
		int abs = Math.abs(value);
		int clamped = Math.clamp(abs, 0, MAX_SINGLE_INFLUENCE);
		score -= clamped;
		score = Math.max(score, MIN + 1);
	}

	/**
	 * add score by specified value
	 * @param value score influence, must be in range of [0 ; {@value Score#MAX_SINGLE_INFLUENCE}]
	 */
	public void rewardBy(int value)
	{
		int abs = Math.abs(value);
		int clamped = Math.clamp(abs, 0, MAX_SINGLE_INFLUENCE);
		score += clamped;
		score = Math.min(score, MAX - 1);
	}

	/**
	 * if it's uncertain on runtime, that a recorded integer results in penalty or reward,
	 * this method can be used instead of clearly stating reward or penalty
	 * @param record value that evaluation depends on
	 * @param threshold limit after which reward triggers if greater
	 * @param rewardAmount possible applicable reward
	 * @param penaltyAmount possible applicable penalty
	 */
	public void rewardIfAboveOtherwisePenalize(int record, int threshold,
												 int rewardAmount, int penaltyAmount)
	{
		if(record > threshold)
		{
			rewardBy(rewardAmount);
		}
		else
		{
			penalizeBy(penaltyAmount);
		}
	}

	/**
	 * if it's uncertain on runtime, that a recorded integer results in penalty or reward,
	 * this method can be used instead of clearly stating reward or penalty
	 * @param record value that evaluation depends on
	 * @param threshold limit after which reward triggers if lower
	 * @param rewardAmount possible applicable reward
	 * @param penaltyAmount possible applicable penalty
	 */
	public void rewardIfBelowOtherwisePenalize(int record, int threshold,
											   int rewardAmount, int penaltyAmount)
	{
		if(record < threshold)
		{
			rewardBy(rewardAmount);
		}
		else
		{
			penalizeBy(penaltyAmount);
		}
	}


	public int score()
	{
		return score;
	}

}
