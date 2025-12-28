package org.simulation;

public enum SimulationStatistic
{
	NAME,
	ITERATION,
	EXPECTED_NUM_MOVES_PLAYED, 	// expected amount of moves played by a bot
	HAND_SIZE, 					// Card amount in players hand at begin of turn
	RISK_LEVEL, 				// risk level of landed endposition
	FWD_MOVEMENTS,				// amount of forward movements
	// through: Forward, Steer, Hook, Ram, Maneuver
	BWD_MOVEMENTS,				// amount of backwards movements
	// through: Rock, Mine, Ram, Hook, Broadside, Maneuver, LayMines
	SWD_MOVEMENTS,   			// amount of sideways movements
	// through: Ram, Maneuver, Steer, BroadSide
	PATH_WALKED,				// sum of walked fields in any direction
	HITS_ON_SHIPS,				// direct ship hits trough:Broadside, Ram, Hook
	ACTIVE_MINES_ON_SHIPS,		// actively placed mines on ship positions
	ACTIVE_MINES_ON_ROCKS,		// actively placed mines on rock positions
	ACTIVE_MINES_ON_MINES,		// actively placed mines on mine positions
	ACTIVE_MINE_COLLISIONS,		// active player collisions with mines
	ACTIVE_ROCK_COLLISIONS, 	// active player collisions with rocks
	TARGETED_BY_SHIPS,  		// amount of times player is active target of Broadside, Ram, Hook
	PASSIVE_MINE_COLLISIONS,	// amount of times player passively collides with mines
	PASSIVE_ROCK_COLLISIONS,	// amount of times player passively collides with rocks
	PASSIVE_MINES_ON_SHIPS,		// amount of times player passively hits other ships with mines
	PASSIVE_MINES_ON_ROCKS,		// amount of times players mine drift destroys rock
	PLACE_AT_END_OF_TURN,				// place of player at the end of the turn
	PLACE_AT_END_OF_TURN_IN_ACTIVES, 	// place of player relative to the active players
	SCORE,                  	// evaluated score of bot move sequence
	PROCESSING_TIME,    		// processing time of bot move calculation
	INACTIVE_TURNS,				// turns in which player did not act
	TURNS_PLAYED,				// amount of turns played in match
	LEADING_TURNS, 				// turns in which player lead at end of turn
	LEADING_ROUNDS,				// rounds in which player lead (1st place in actives)
	FINAL_PLACE,				// final place in match
	LAY_MINES_MOVES,
	FORWARD_MOVES,
	BROADSIDE_MOVES,
	RAM_MOVES,
	MANEUVER_MOVES,
	STEER_MOVES,
	HOOK_MOVES,
	CARD_SEQUENCE,
	POSITIONS,
	HIT_SEQUENCE,
	EXPECTED_POSITION_AFTER_TURN,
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
