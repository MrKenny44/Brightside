package org.model.board.stats;

import org.model.board.Coordinate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.model.board.stats.StatisticIndex.*;

public class TurnStatistics
{
	Map<String, Integer> movesPlayed;		// played moves in turn
	List<String> cardSequence; 				// order of played cards
	List<Coordinate> positions; 			// positions after each movement in order
	List<Integer> hitSequence; 				// sequence of opponent ids in turn

	/* Bot Statistic */						// expected position of bot at end of turn
	Coordinate expectedPositionAfterTurn = new Coordinate(-1,-1);

	// actual endposition at end of turn
	Coordinate endPosition = new Coordinate(-1,-1);

	int[] singleStatBuffer;					// collection of all StatisticIndex types

	public TurnStatistics()
	{
		singleStatBuffer = new int[StatisticIndex.values().length];
		movesPlayed = new HashMap<>();
		cardSequence = new ArrayList<>();
		positions = new ArrayList<>();
		hitSequence = new ArrayList<>();
	}

	public Map<String, Integer> movesPlayed()
	{
		return movesPlayed;
	}

	public List<String> cardSequence()
	{
		return cardSequence;
	}

	public List<Integer> hitSequence()
	{
		return hitSequence;
	}

	public List<Coordinate> positions()
	{
		return positions;
	}

	public Coordinate expectedEndPosition()
	{
		return expectedPositionAfterTurn;
	}

	public Coordinate endPosition()
	{
		return endPosition;
	}

	public int handSize()
	{
		return singleStatBuffer[HAND_SIZE.ordinal()];
	}

	public int riskLevel()
	{
		return singleStatBuffer[RISK_LEVEL.ordinal()];
	}

	public int pathWalked()
	{
		return singleStatBuffer[PATH_WALKED.ordinal()];
	}

	public int forwardMovements()
	{
		return singleStatBuffer[FWD_MOVEMENTS.ordinal()];
	}

	public int backwardsMovements()
	{
		return singleStatBuffer[BWD_MOVEMENTS.ordinal()];
	}

	public int sidewaysMovements()
	{
		return singleStatBuffer[SWD_MOVEMENTS.ordinal()];
	}

	public int hitsOnShips()
	{
		return singleStatBuffer[HITS_ON_SHIPS.ordinal()];
	}

	public int activeMineOnShip()
	{
		return singleStatBuffer[ACTIVE_MINES_ON_SHIPS.ordinal()];
	}

	public int activeMineOnRock()
	{
		return singleStatBuffer[ACTIVE_MINES_ON_ROCKS.ordinal()];
	}

	public int activeMineOnMine()
	{
		return singleStatBuffer[ACTIVE_MINES_ON_MINES.ordinal()];
	}

	public int activeMineCollisions()
	{
		return  singleStatBuffer[ACTIVE_MINE_COLLISIONS.ordinal()];
	}

	public int activeRockCollisions()
	{
		return  singleStatBuffer[ACTIVE_ROCK_COLLISIONS.ordinal()];
	}

	public int passiveMineCollisions()
	{
		return  singleStatBuffer[PASSIVE_MINE_COLLISIONS.ordinal()];
	}

	public int passiveRockCollisions()
	{
		return  singleStatBuffer[PASSIVE_ROCK_COLLISIONS.ordinal()];
	}

	public int passiveMineOnShip()
	{
		return  singleStatBuffer[PASSIVE_MINES_ON_SHIPS.ordinal()];
	}

	public int passiveMineOnRock()
	{
		return  singleStatBuffer[PASSIVE_MINES_ON_ROCKS.ordinal()];
	}

	public int placeAtEndOfTurn()
	{
		return singleStatBuffer[PLACE_AT_END_OF_TURN.ordinal()];
	}

	public int placeAtEndOfTurnInActives()
	{
		return singleStatBuffer[PLACE_AT_END_OF_TURN_IN_ACTIVES.ordinal()];
	}

	public int score()
	{
		return singleStatBuffer[SCORE.ordinal()];
	}

	public int processingTime()
	{
		return singleStatBuffer[PROCESSING_TIME.ordinal()];
	}

	public int targetedByShips()
	{
		return singleStatBuffer[TARGETED_BY_SHIPS.ordinal()];
	}

	public int inactiveTurn()
	{
		return singleStatBuffer[INACTIVE_TURNS.ordinal()];
	}

	public int leadingTurns()
	{
		return singleStatBuffer[LEADING_TURNS.ordinal()];
	}

	public int leadingRounds()
	{
		return singleStatBuffer[LEADING_ROUNDS.ordinal()];
	}

	public int finalPlace()
	{
		return singleStatBuffer[FINAL_PLACE.ordinal()];
	}

	public int expectedNumberOfMovesPlayed()
	{
		return singleStatBuffer[EXPECTED_NUM_MOVES_PLAYED.ordinal()];
	}

	public int getSingleIntegerVal(StatisticIndex index)
	{
		return singleStatBuffer[index.ordinal()];
	}


}
