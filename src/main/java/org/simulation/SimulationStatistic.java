package org.simulation;

public enum SimulationStatistic
{
	NAME,
	ITERATION,
	PLACE,
	AVG_PLACE,
	AVG_PLACE_IN_ACTIVES,
	TIMES_PLAYER_LEAD,
	MEAN_PROCESSING_TIME,
	MEDIAN_PROCESSING_TIME,
	Q3_PROCESSING_TIME,
	PATH_WALKED,
	TURNS_PLAYED,
	INACTIVE_TURNS,
	FORWARD_MOVEMENTS,
	SIDEWAYS_MOVEMENTS,
	BACKWARDS_MOVEMENTS,
	HITS_ON_SHIPS,
	TARGETED_BY_SHIPS,
	CLEAR_MINES,
	DESTROYED_MINES,
	DESTROYED_ROCKS,
	DAMAGE_MINES,
	MINE_COLLISIONS,
	ROCK_COLLISIONS,
	LAY_MINES_MOVES,
	FORWARD_MOVES,
	BROADSIDE_MOVES,
	RAM_MOVES,
	MANEUVER_MOVES,
	STEER_MOVES,
	HOOK_MOVES
	;

	/* average ranking during match
	 * amount of times a bot has been first
	 *
	 */

	public static String[] stringValues()
	{
		SimulationStatistic[] keyFigures = SimulationStatistic.values();
		String[] values = new String[keyFigures.length];
		for(SimulationStatistic keyFigure : keyFigures)
		{
			values[keyFigure.ordinal()] = keyFigure.toString();
		}

		return values;
	}


}
