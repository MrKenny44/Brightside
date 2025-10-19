package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TurnBasedBoardStatistics implements BoardStatistics
{

	int roundsPlayed = 1;

	List<Player> players;
	Map<Integer, List<PlayerStatistics>> playerStats;


	@Override
	public void incrementMovePlayed(Move move, int playerID)
	{

	}

	@Override
	public void incrementTurnsPlayed(int playerID)
	{

	}

	@Override
	public void recordInactiveTurn(int playerID)
	{

	}

	@Override
	public void incrementHitsOnShips(int playerID)
	{

	}

	@Override
	public void incrementShipCollisions(int playerID)
	{

	}

	@Override
	public void incrementPathMoved(int playerID, Coordinate origin, Coordinate destination)
	{

	}

	@Override
	public void incrementMineStats(int targetID, int placerID)
	{

	}

	@Override
	public void incrementClearMines(int playerID, boolean isMine)
	{

	}

	@Override
	public void incrementMineCollisions(int playerID)
	{

	}

	@Override
	public void incrementRockCollisions(int playerID)
	{

	}

	@Override
	public void setPlace(int playerID)
	{

	}

	@Override
	public void setRoundsPlayed(int roundsPlayed)
	{

	}

	@Override
	public void collectProcessingTime(int playerID, long time)
	{

	}

	@Override
	public void collectPlaceAtEndOfTurn(int playerID, Board board)
	{

	}

	@Override
	public PlayerStatistics playerStats(int id)
	{
		return playerStats.get(id).getLast();
	}

	@Override
	public List<Player> players()
	{
		return players;
	}

	@Override
	public void initializeWithPlayers(List<Player> players)
	{
		this.players = players;
		playerStats = new HashMap<>();

		for(Player player : players)
		{
			playerStats.put(player.getPlayerID(), new ArrayList<>());
			PlayerStatistics stats = new PlayerStatistics();
			playerStats.get(player.getPlayerID()).add(stats);
			stats.place = players.size();
		}

	}

	private boolean playerStatsIsSet()
	{
		return playerStats != null && !playerStats.isEmpty();
	}
}
