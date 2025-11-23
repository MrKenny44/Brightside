package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.player.Player;
import org.util.UnderConstruction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BoardStatistics
{

	Map<Integer, List<TurnStatistic>> playerStats;

	public void initializeWithPlayers(List<Integer> players)
	{
		playerStats = new HashMap<>();

		for(int playerID : players)
		{
			playerStats.put(playerID, new ArrayList<>());

			currentStatOf(playerID).place = players.size();
		}

	}

	public void pushNew(int playerID)
	{
		TurnStatistic stats = new TurnStatistic();
		statisticsList(playerID).add(stats);
	}

	public void reset(int playerID)
	{
		statisticsList(playerID).removeLast();
		pushNew(playerID);
	}

	/// -------------------------

	public void incrementMovePlayed(int playerID, Move move)
	{
		int val = 1;
		if(currentStatOf(playerID).movesPlayed.get(move.getClass().getSimpleName()) != null)
		{
			val += currentStatOf(playerID).movesPlayed.get(move.getClass().getSimpleName());
		}
		currentStatOf(playerID).movesPlayed.put(move.getClass().getSimpleName(), val);
	}

	/*Bot Statistic*/
	public void setExpectedNumberOfMoves(int playerID, int numMoves)
	{
		currentStatOf(playerID).expectedNumberOfMovesPlayed = numMoves;
	}

	public void addToMoveSequence(int playerID, Move move)
	{
		currentStatOf(playerID).moveSequence.add(move.getClass().getSimpleName());
	}

	public void setHandSize(int playerID, int handSize)
	{
		currentStatOf(playerID).handSize = handSize;
	}

	public void addPosition(int playerID, Coordinate position)
	{
		currentStatOf(playerID).positions.add(position);
	}

	/* Bot Statistic */
	public void setExpectedPositionAtEndOfTurn(int playerID, Coordinate position)
	{
		currentStatOf(playerID).expectedPositionAfterTurn = position;
	}

	public void setRiskLevelOfEndposition(int playerID, Coordinate position)
	{
		throw new UnderConstruction();
	}

	public void incrementMovement(int playerID, Coordinate origin,
								  Coordinate destination)
	{

		int laneDelta = Math.abs(destination.lane() - origin.lane());
		int progressDifference = destination.progress() - origin.progress();
		int progressDelta = Math.abs(progressDifference);
		incrementSidewaysMovement(playerID, laneDelta);
		if(progressDifference > 0)
		{
			incrementForwardMovement(playerID, progressDelta);
		}
		else
		{
			incrementBackwardsMovement(playerID, progressDelta);
		}
		currentStatOf(playerID).pathWalked++;
	}

	private void incrementForwardMovement(int playerID, int amount)
	{
		currentStatOf(playerID).forwardMovements += amount;
	}

	private void incrementSidewaysMovement(int playerID, int amount)
	{
		currentStatOf(playerID).sidewaysMovements += amount;
	}

	private void incrementBackwardsMovement(int playerID, int amount)
	{
		currentStatOf(playerID).backwardsMovements += amount;
	}

	public void incrementHitsOnShips(int playerID)
	{
		currentStatOf(playerID).hitsOnShips++;
	}

	public void incrementActiveMineOnShip(int playerID)
	{
		currentStatOf(playerID).activeMineOnShip++;
	}

	public void incrementActiveMineOnRck(int playerID)
	{
		currentStatOf(playerID).activeMineOnRock++;
	}

	public void incrementActiveMineOnMine(int playerID)
	{
		currentStatOf(playerID).activeMineOnMine++;
	}

	public void collectPlaceAtEndOfTurn(int playerID, Board board, int numberOfWinners)
	{
		int placeOfAll = findCurrentPlaceOfPlayer(playerID, board,
			numberOfWinners, false);
		int placeOfActives = findCurrentPlaceOfPlayer(playerID, board,
			0, true);

		currentStatOf(playerID).placeAtEndOfTurn = placeOfAll;
		currentStatOf(playerID).placeAtEndOfTurnInActives = placeOfActives;
	}


	/* Bot Statistic */
	public void setScore(int playerID, int score)
	{
		currentStatOf(playerID).score = score;
	}

	/* Bot Statistic */
	public void setProcessingTime(int playerID, long processingTime)
	{
		currentStatOf(playerID).processingTime = processingTime;
	}

	public void incrementTargetedByShips(int playerID)
	{
		currentStatOf(playerID).targetedByShips++;
	}

	public void incrementDamageMines(int playerID)
	{
		currentStatOf(playerID).damageMines++;
	}

	public void incrementMineCollisions(int playerID)
	{
		currentStatOf(playerID).mineCollisions++;
	}

	public void incrementRockCollisions(int playerID)
	{
		currentStatOf(playerID).rockCollisions++;
	}

	public void incrementTurnsPlayed(int playerID)
	{
		currentStatOf(playerID).turnsPlayed++;
	}

	public void incrementInactiveTurns(int playerID)
	{
		currentStatOf(playerID).inactiveTurns++;
	}

	public void incrementLeadingTurns(int playerID)
	{
		currentStatOf(playerID).leadingTurns++;
	}

	public void setFinalPlace(int playerID)
	{
		throw new UnderConstruction();
	}

	public void incrementClearMines(int playerID)
	{
		currentStatOf(playerID).clearMines++;
	}

	public void incrementDestroyedMines(int playerID)
	{
		currentStatOf(playerID).destroyedMines++;
	}

	public void incrementDestroyedRocks(int playerID)
	{
		currentStatOf(playerID).destroyedRocks++;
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

	TurnStatistic currentStatOf(int playerId)
	{
		return playerStats.get(playerId).getLast();
	}

	List<TurnStatistic> statisticsList(int playerID)
	{
		return playerStats.get(playerID);
	}

	PlayerStatistics summarize(int playerID)
	{
		PlayerStatistics stats = new PlayerStatistics();
		//TODO: iterate over all stat objects and sum up stats
		throw new UnderConstruction();
	}

}
