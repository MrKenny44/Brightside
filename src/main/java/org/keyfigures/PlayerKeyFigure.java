package org.keyfigures;

public enum PlayerKeyFigure
{
	NAME,
	ITERATION,
	PLACE,
	MEAN_PROCESSING_TIME,
	MEDIAN_PROCESSING_TIME,
	Q3_PROCESSING_TIME,
	PATH_WALKED,
	TURNS_PLAYED,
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
	ROCK_COLLISIONS;

	/* average ranking during match
	* inactive turns
	* amount of times a bot has been first
	*
	*/

	public static String[] stringValues()
	{
		PlayerKeyFigure[] keyFigures = PlayerKeyFigure.values();
		String[] values = new String[keyFigures.length];
		for(PlayerKeyFigure keyFigure : keyFigures)
		{
			values[keyFigure.ordinal()] = keyFigure.toString();
		}

		return values;
	}


}
