package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.player.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Was ist zutun?
 * Hashmap - playerID, List of Playerstatistics
 * accessor methoden die automatisch auf das richtige playerstats objekt verweisen
 * commit -> temp Playerstats wird in der Liste "gespeichert"
 * rollback -> temp Playerstats wird gecleared
 *
 */
public class OngoingBoardStatisticsOld implements BoardStatisticsOld
{
    int roundsPlayed = 1;

    List<Player> players;
    Map<Integer, PlayerStatistics> playerStats;

    int winnerCount = 0;

    @Override
    public void incrementMovePlayed(Move move, int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            int val = 1;
            if(playerStats.get(playerID).movesPlayed.get(move.getClass().getSimpleName()) != null)
            {
                val += playerStats.get(playerID).movesPlayed.get(move.getClass().getSimpleName());
            }
            playerStats.get(playerID).movesPlayed.put(move.getClass().getSimpleName(), val);
        }
    }

    @Override
    public void incrementTurnsPlayed(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).turnsPlayed++;
        }
    }

    @Override
    public void recordInactiveTurn(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).inactiveTurns++;
        }
    }

    @Override
    public void incrementHitsOnShips(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).hitsOnShips++;
        }
    }

    @Override
    public void incrementShipCollisions(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).targetedByShips++;
        }
    }

    @Override
    public void incrementPathMoved(int playerID, Coordinate origin, Coordinate destination)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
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
            playerStats.get(playerID).pathWalked++;
        }
    }

    @Override
    public void incrementMineStats(int targetID, int placerID)
    {
        incrementMineCollisions(targetID);
        incrementDamageMines(placerID);
    }

    @Override
    public void incrementClearMines(int playerID, boolean isMine)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).clearMines++;
            if(isMine)
            {
                playerStats.get(playerID).destroyedMines++;
            }
            else
            {
                playerStats.get(playerID).destroyedRocks++;
            }
        }
    }

    private void incrementDamageMines(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).damageMines++;
        }
    }

    @Override
    public void incrementMineCollisions(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).mineCollisions++;
        }
    }


    @Override
    public void incrementRockCollisions(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).rockCollisions++;
        }
    }


    private void incrementSidewaysMovement(int playerID, int amount)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).sidewaysMovements += amount;
        }
    }

    private void incrementForwardMovement(int playerID, int amount)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).forwardMovements += amount;
        }
    }

    private void incrementBackwardsMovement(int playerID, int amount)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).backwardsMovements += amount;
        }
    }

    @Override
    public void setPlace(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).place = ++winnerCount;
        }
    }

    @Override
    public void setRoundsPlayed(int roundsPlayed)
    {
        if(playerStatsIsSet())
        {
            this.roundsPlayed = roundsPlayed;
        }
    }

    @Override
    public void collectProcessingTime(int playerID, long time)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).processingTimes.add(time);
        }
    }

    @Override
    public void collectPlaceAtEndOfTurn(int playerID, Board board, int numberOfWinners)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            int placeOfAll = findCurrentPlaceOfPlayer(playerID, board,
                numberOfWinners, false);
            int placeOfActives = findCurrentPlaceOfPlayer(playerID, board,
                0, true);
            playerStats.get(playerID).placesAtEndOfTurn.add(placeOfAll);
            playerStats.get(playerID).placesAtEndOfTurnInActives.add(placeOfActives);
        }
    }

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
				: playerStats(playerID).place;
		}
		return 1 + winnersCount + (int) board.boardLayout().keySet()
			.stream()
			.filter(coordinate -> board.boardLayout().get(coordinate).isShip())
			.filter(coordinate -> coordinate.progress() > playerProgress)
			.count();
	}

    @Override
    public PlayerStatistics playerStats(int id)
    {
        return playerStats.get(id);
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
            PlayerStatistics playerStatistics = new PlayerStatistics();
            playerStats.put(player.getPlayerID(), playerStatistics);
            playerStatistics.place = players.size();
        }
    }

    public void printStats()
    {
        System.out.println("-----------------------------------------------------");
        System.out.println("=== Game Statistics ===\n");
        System.out.println("Rounds : " + roundsPlayed);
        for(var idToStats : playerStats.entrySet())
        {
            System.out.println("Player : " + idToStats.getKey());
            idToStats.getValue().printGameStats();
        }
    }

    private boolean playerStatsIsSet()
    {
        return playerStats != null && !playerStats.isEmpty();
    }

}