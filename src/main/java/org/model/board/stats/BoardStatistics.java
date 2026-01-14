package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Collision;
import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.match.Setup;
import org.model.moves.Move;
import org.model.player.strategy.EvaluationUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.model.board.stats.StatisticIndex.*;

public class BoardStatistics
{
	Map<Integer, List<TurnStatistics>> playerStats = new HashMap<>();

	private AccumulatedStatistics ongoingStatistics;

	private boolean isMineDrift = false;

	private int currentTurnID;

	// setup
	public void initializeWithPlayers(int[] players, int startingPlayer)
	{
		for(int playerID : players)
		{
			playerStats.put(playerID, new ArrayList<>());
			pushNew(playerID);

			setDefaultsOnStart(playerID);
		}

		ongoingStatistics = new AccumulatedStatistics(playerStats);

		setCurrentTurnID(startingPlayer);

	}

	private void setDefaultsOnStart(int playerID)
	{
		setHandSize(playerID, Setup.STARTING_HAND_SIZE);
		setFinalPlace(playerID, playerStats.size());
	}

	public void pushNew(int playerID)
	{
		TurnStatistics stats = new TurnStatistics();
		statisticsList(playerID).add(stats);
		setCurrentTurnID(playerID);
	}



	public void setDriftingOperation(boolean isMineDrift)
	{
		this.isMineDrift = isMineDrift;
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

	public void appendToHitSequence(int playerID, int targetID)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).hitSequence.add(targetID);
		}
	}

	public void setRiskLevelOfEndposition(int playerID, Match match)
	{
		if(match.activePlayerIDs().contains(currentTurnID))
		{
			int riskLevel = calculateRiskLevel(match);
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

	public void incrementTargetedByShips(int playerID)
	{
		incrementSingleIntegerStat(playerID, TARGETED_BY_SHIPS);
	}

	public void incrementHitsOnShips(int playerID)
	{
		incrementSingleIntegerStat(playerID, HITS_ON_SHIPS);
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
			if(placeOfActives == 1)
			{
				incrementLeadingTurns(playerID);
			}
			setSingleIntegerStat(playerID, placeOfAll, PLACE_AT_END_OF_TURN);
			setSingleIntegerStat(playerID, placeOfActives, PLACE_AT_END_OF_TURN_IN_ACTIVES);
		}
	}

	public void setLeadingRound(Board board, int numberOfWinners)
	{
		for(int playerID : playerStats.keySet())
		{
			int placeInActives = findCurrentPlaceOfPlayer(playerID, board,
				numberOfWinners, true);
			if(placeInActives == 1)
			{
				incrementSingleIntegerStat(playerID, LEADING_ROUNDS);
				return;
			}
		}
	}


	/* Bot Statistic */
	public void setScore(int playerID, int score)
	{
		setSingleIntegerStat(playerID, score, SCORE);
	}

	/* Bot Statistic */
	public void setProcessingTime(int playerID, int processingTime)
	{
		setSingleIntegerStat(playerID, processingTime, PROCESSING_TIME);
	}

	/*Bot Statistic*/
	public void setExpectedNumberOfMoves(int playerID, int numMoves)
	{
		setSingleIntegerStat(playerID, numMoves, EXPECTED_NUM_MOVES_PLAYED);
	}

	/* Bot Statistic */
	public void setExpectedPositionAtEndOfTurn(int playerID, Coordinate position)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).expectedPositionAfterTurn = position;
		}
	}

	public void setEndPosition(int playerID, Coordinate position)
	{
		if(playerStats.containsKey(playerID))
		{
			currentStatOf(playerID).endPosition = position;
		}
	}

	public void setInactiveTurnIfTrue(int playerID)
	{
		if(currentStatOf(playerID).movesPlayed().isEmpty())
		{
			setSingleIntegerStat(playerID,1, INACTIVE_TURNS);
		}
	}

	public void incrementLeadingTurns(int playerID)
	{
		incrementSingleIntegerStat(playerID, LEADING_TURNS);
	}

	public void setFinalPlace(int playerID, int place)
	{
		if(playerStats.containsKey(playerID))
		{
			setSingleIntegerStat(playerID, place, FINAL_PLACE);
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
				incrementSingleIntegerStat(mineID, ACTIVE_MINES_ON_MINES);
			}

			case MINE_LANDS_ON_ROCK ->
			{
				int mineID = ((Mine) placedEntity).playerID();
				incrementSingleIntegerStat(mineID, isMineDrift
					? PASSIVE_MINES_ON_ROCKS : ACTIVE_MINES_ON_ROCKS);
			}

			case MINE_LANDS_ON_SHIP ->
			{
				var shipID = ((Ship) preexistingEntity).playerID();
				var mineID = ((Mine) placedEntity).playerID();
				if(shipID != mineID)
				{
					incrementSingleIntegerStat(mineID, isMineDrift
						? PASSIVE_MINES_ON_SHIPS : ACTIVE_MINES_ON_SHIPS);
				}
				incrementSingleIntegerStat(shipID, PASSIVE_MINE_COLLISIONS);
				appendToHitSequence(mineID, shipID);
			}

			case SHIP_LANDS_ON_MINE ->
			{
				var shipID = ((Ship) placedEntity).playerID();
				var mineID = ((Mine) preexistingEntity).playerID();
				incrementSingleIntegerStat(shipID, currentPlayerIsActivelyColliding(shipID)
					? ACTIVE_MINE_COLLISIONS : PASSIVE_MINE_COLLISIONS);
				incrementSingleIntegerStat(mineID, PASSIVE_MINES_ON_SHIPS);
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
			// player not on board anymore means finished already
			return inActives
				? 1	// if we look in active players place is first
				: currentStatOf(playerID).finalPlace(); // else use final place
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

	public int finalPlaceOf(int playerID)
	{
		return statisticsList(playerID).getLast().finalPlace();
	}

	public List<TurnStatistics> statisticsList(int playerID)
	{
		return playerStats.get(playerID);
	}

	public AccumulatedStatistics ongoingStatistics()
	{
		return ongoingStatistics;
	}


	private int calculateRiskLevel(Match match)
	{
		int scoreOfEndPosition = evaluateEndPosition(match);
		// positive NO RISK
		if(scoreOfEndPosition >= 0)
		{
			return 1;
		}
		// -5 to -1 LOW RISK
		if(scoreOfEndPosition >= -5)
		{
			return 2;
		}
		// -10 to -6 MEDIUM RISK
		if(scoreOfEndPosition >= -10)
		{
			return 3;
		}
		// -15 to -11 HIGH RISK
		if(scoreOfEndPosition >= -15)
		{
			return 4;
		}
		// < -15 VERY HIGH RISK
		return 5;
	}

	private int evaluateEndPosition(Match match)
	{
		int score = 0;
		score += evaluatePositionBehind(match);
		score += evaluatePositionsInFront(match);

		return score;
	}

	// entity -> player
	private int evaluatePositionBehind(Match match)
	{
		Coordinate playerPosition = match.currentPlayerPosition();
		Coordinate entityPosition = new Coordinate(playerPosition.lane(),
			playerPosition.progress()-1);
		if(match.board().boardLayout().get(entityPosition) != null)
		{
			Entity entity = match.board().boardLayout().get(entityPosition);
			return switch (entity)
			{
				case Rock _ , Mine _ -> -5;
				case Ship _ -> 5;
			};
		}
		else
		{
			entityPosition = new Coordinate(playerPosition.lane(),
				playerPosition.progress()-2);
			if(match.board().boardLayout().get(entityPosition) != null)
			{
				Entity entity = match.board().boardLayout().get(entityPosition);
				return switch (entity)
				{
					case Rock _, Mine _ -> -10;
					case Ship _ -> 2;
				};
			}
		}
		return 0;
	}

	// player -> entity
	private int evaluatePositionsInFront(Match match)
	{
		Coordinate playerPosition = match.currentPlayerPosition();
		Coordinate entityPosition = new Coordinate(playerPosition.lane(),
			playerPosition.progress()+1);
		if(match.board().boardLayout().containsKey(entityPosition))
		{
			Entity entity = match.board().boardLayout().get(entityPosition);
			return switch (entity)
			{
				case Rock _ -> -1;
				case Mine _ -> -10;
				case Ship _ -> -4;
			};
		}
		else
		{
			entityPosition = new Coordinate(playerPosition.lane(),
				playerPosition.progress()+2);
			if(match.board().boardLayout().containsKey(entityPosition))
			{
				Entity entity = match.board().boardLayout().get(entityPosition);
				if(entity.isShip())
				{
					return -1;
				}
			}
		}
		return 0;
	}


}
