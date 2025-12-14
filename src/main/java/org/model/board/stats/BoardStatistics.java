package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Collision;
import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.Move;
import org.model.player.strategy.HeuristicEvaluation;
import org.util.UnderConstruction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.model.board.stats.StatisticIndex.*;

public class BoardStatistics
{

	Map<Integer, List<TurnStatistics>> playerStats = new HashMap<>();

	Map<Integer, PlayerStatistics> summarizedStats = new HashMap<>();

	private boolean isMineDrift = false;

	private int currentTurnID;

	// setup
	public void initializeWithPlayers(int[] players, int startingPlayer)
	{
		for(int playerID : players)
		{
			playerStats.put(playerID, new ArrayList<>());
			pushNew(playerID);

			summarizedStats.put(playerID, new PlayerStatistics());

			setDefaultsOnStart(playerID);
		}

		setCurrentTurnID(startingPlayer);

	}

	private void pushNew(int playerID)
	{
		TurnStatistics stats = new TurnStatistics();
		statisticsList(playerID).add(stats);
	}

	// resetTurn
	public void reset(int playerID)
	{
		statisticsList(playerID).removeLast();
		pushNew(playerID);
	}

	// endturn
	public void pushNewAndSummarize(int playerID)
	{
		addToSummarization(playerID);
		pushNew(playerID);
		setCurrentTurnID(playerID);
	}

	private void addToSummarization(int playerID)
	{
		TurnStatistics currentTurnStats = currentStatOf(playerID);
		summarizedStatOf(playerID).accumulateTurnStatistic(playerID, currentTurnStats);
	}

	public void setDriftingOperation(boolean isMineDrift)
	{
		this.isMineDrift = true;
	}

	public void setCurrentTurnID(int playerID)
	{
		this.currentTurnID = playerID;
	}

	/// -------------------------

	public void incrementMovePlayedAndAddSequence(int playerID, Card card, Move move)
	{
		if(playerStats.containsKey(playerID))
		{
			int val = 1;
			if(currentStatOf(playerID).movesPlayed.get(move.getClass().getSimpleName()) != null)
			{
				val += currentStatOf(playerID).movesPlayed.get(move.getClass().getSimpleName());
			}
			currentStatOf(playerID).movesPlayed.put(move.getClass().getSimpleName(), val);

			addToCardSequence(playerID, card);
		}
	}

	/*Bot Statistic*/
	public void setExpectedNumberOfMoves(int playerID, int numMoves)
	{
		setSingleIntegerStat(playerID, numMoves, EXPECTED_NUM_MOVES_PLAYED);
	}

	public void addToCardSequence(int playerID, Card card)
	{
		currentStatOf(playerID).cardSequence.add(card.getClass().getSimpleName());
	}

	public void setHandSize(int playerID, int handSize)
	{
		setSingleIntegerStat(playerID, handSize, HAND_SIZE);
	}

	public void addPosition(int playerID, Coordinate position)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).positions.add(position);
		}
	}

	/* Bot Statistic */
	public void setExpectedPositionAtEndOfTurn(int playerID, Coordinate position)
	{
		currentStatOf(playerID).expectedPositionAfterTurn = position;
	}

	public void appendToHitSequence(int playerID, int targetID)
	{
		currentStatOf(playerID).hitSequence.add(targetID);
	}

	public void setRiskLevelOfEndposition(int playerID, Match match)
	{
		if(match.activePlayerIDs().contains(currentTurnID))
		{
			int scoreOfEndPosition =  HeuristicEvaluation.evaluateEndPosition(match);
			int riskLevel = HeuristicEvaluation.calculateRiskLevel(scoreOfEndPosition);
			setSingleIntegerStat(playerID, riskLevel, RISK_LEVEL);
		}
		else
		{
			setSingleIntegerStat(playerID, 0, RISK_LEVEL);
		}
	}

	public void incrementMovement(int playerID, Coordinate origin,
								  Coordinate destination)
	{

		int laneDelta = Math.abs(destination.lane() - origin.lane());
		int progressDifference = destination.progress() - origin.progress();
		int progressDelta = Math.abs(progressDifference);
		incrementSingleIntegerStat(playerID, laneDelta, SWD_MOVEMENTS);
		if(progressDifference > 0)
		{
			incrementSingleIntegerStat(playerID, progressDelta, FWD_MOVEMENTS);
		}
		else
		{
			incrementSingleIntegerStat(playerID, progressDelta, BWD_MOVEMENTS);
		}
		incrementSingleIntegerStat(playerID, PATH_WALKED);
	}

	public void incrementSingleIntegerStat(int playerID, StatisticIndex index)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).singleStatBuffer[index.ordinal()]++;
		}
	}

	public void incrementSingleIntegerStat(int playerID, int val, StatisticIndex index)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).singleStatBuffer[index.ordinal()] += val;
		}
	}

	public void setSingleIntegerStat(int playerID, int val, StatisticIndex index)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).singleStatBuffer[index.ordinal()] = val;
		}
	}

	public void collectPlaceAtEndOfTurn(int playerID, Board board, int numberOfWinners)
	{
		if(playerStats.containsKey(playerID))
		{
			int placeOfAll = findCurrentPlaceOfPlayer(playerID, board,
				numberOfWinners, false);
			int placeOfActives = findCurrentPlaceOfPlayer(playerID, board,
				0, true);

			currentStatOf(playerID).placeAtEndOfTurn = placeOfAll;
			currentStatOf(playerID).placeAtEndOfTurnInActives = placeOfActives;
		}
	}


	/* Bot Statistic */
	public void setScore(int playerID, int score)
	{
		currentStatOf(playerID).score = score;
	}

	/* Bot Statistic */
	public void setProcessingTime(int playerID, int processingTime)
	{
		setSingleIntegerStat(playerID, processingTime, PROCESSING_TIME);
	}


	public void setInactiveTurnIfTrue(int playerID)
	{
		if(currentStatOf(playerID).movesPlayed().isEmpty())
		{
			setSingleIntegerStat(playerID,1, StatisticIndex.INACTIVE_TURNS);
		}
	}

	public void incrementLeadingTurns(int playerID)
	{
		currentStatOf(playerID).leadingTurns++;
	}

	public void setFinalPlace(int playerID, int place)
	{
		if(playerStats.containsKey(playerID))
		{
			setSingleIntegerStat(playerID, place, PLACE);
		}
	}

	public void resolveCollisionStatistics(Collision collision,
										   Entity placedEntity,
										   Entity preexistingEntity)
	{
		switch(collision)
		{
			case MINE_LANDS_ON_MINE ->
			{
				int mineID = ((Mine) placedEntity).playerID();
				incrementSingleIntegerStat(mineID, isMineDrift
					? PASSIVE_MINE_ON_MINE : ACTIVE_MINES_ON_MINES);
			}

			case MINE_LANDS_ON_ROCK ->
			{
				int mineID = ((Mine) placedEntity).playerID();
				incrementSingleIntegerStat(mineID, isMineDrift
					? PASSIVE_MINE_ON_ROCK : ACTIVE_MINES_ON_ROCKS);
			}

			case MINE_LANDS_ON_SHIP ->
			{
				var shipID = ((Ship) preexistingEntity).playerID();
				var mineID = ((Mine) placedEntity).playerID();
				incrementSingleIntegerStat(mineID, isMineDrift
					? PASSIVE_MINE_ON_SHIP : ACTIVE_MINES_ON_SHIPS);
				incrementSingleIntegerStat(shipID, PASSIVE_MINE_COLLISIONS);

			}

			case SHIP_LANDS_ON_MINE ->
			{
				var shipID = ((Ship) placedEntity).playerID();
				var mineID = ((Mine) preexistingEntity).playerID();
				incrementSingleIntegerStat(shipID, currentPlayerIsActivelyColliding(shipID)
					? ACTIVE_MINE_COLLISIONS : PASSIVE_MINE_COLLISIONS);
				incrementSingleIntegerStat(mineID, PASSIVE_MINE_ON_SHIP);
			}

			case SHIP_LANDS_ON_ROCK ->
			{
				var shipID = ((Ship) placedEntity).playerID();
				incrementSingleIntegerStat(shipID, currentPlayerIsActivelyColliding(shipID)
					? ACTIVE_ROCK_COLLISIONS : PASSIVE_ROCK_COLLISIONS);
			}

			default -> throw new RuntimeException("Unknown collision type");
		}
	}



	private boolean currentPlayerIsActivelyColliding(int playerID)
	{
		return playerID == currentTurnID;
	}


	/// -------------------------

	private int findCurrentPlaceOfPlayer(
		int playerID,
		Board board,
		int winnersCount,
		boolean inActives)
	{
		int playerProgress;
		try
		{
			playerProgress = board.findShip(playerID).e1().progress();
		}
		catch(Exception _)
		{
			return inActives
				? 1
				: currentStatOf(playerID).place;
		}
		return 1 + winnersCount + (int) board.boardLayout().keySet()
			.stream()
			.filter(coordinate -> board.boardLayout().get(coordinate).isShip())
			.filter(coordinate -> coordinate.progress() > playerProgress)
			.count();
	}

	TurnStatistics currentStatOf(int playerId)
	{
		return playerStats.get(playerId).getLast();
	}

	PlayerStatistics summarizedStatOf(int playerId)
	{
		return summarizedStats.get(playerId);
	}

	List<TurnStatistics> statisticsList(int playerID)
	{
		return playerStats.get(playerID);
	}

	PlayerStatistics summarize(int playerID)
	{
		PlayerStatistics stats = new PlayerStatistics();
		//TODO: iterate over all stat objects and sum up stats
		throw new UnderConstruction();
	}

	private void setDefaultsOnStart(int playerID)
	{
		setHandSize(playerID, Setup.STARTING_HAND_SIZE);
		setFinalPlace(playerID, playerStats.size());
	}

	/*private void withPlayer(int playerID, Consumer<TurnStatistics> action)
	{
		if (!isValidPlayer(playerID))
		{
			return;
		}
		action.accept(currentStatOf(playerID));
	}

	private boolean isValidPlayer(int playerID)
	{
		return playerStats.containsKey(playerID);
	}*/

}
