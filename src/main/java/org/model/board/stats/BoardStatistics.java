package org.model.board.stats;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.moves.Move;
import org.model.player.Player;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BoardStatistics
{
    int roundsPlayed = 1;

    List<Player> players;
    Map<Integer, StatHolder> playerStats;

    int winnerCount = 0;


    public BoardStatistics()
    {
        playerStats = new HashMap<>();
    }

    public BoardStatistics(List<Player> players)
    {
        this.players = players;
        playerStats = new HashMap<>();

        for (Player player : players)
        {
            StatHolder statHolder = new StatHolder();
            playerStats.put(player.getPlayerID(), statHolder);
            statHolder.place = players.size();
        }
    }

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

    public void incrementTurnsPlayed(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).turnsPlayed++;
        }
    }

    public void incrementHitsOnShips(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).hitsOnShips++;
        }
    }

    public void incrementShipCollisions(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).targetedByShips++;
        }
    }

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

            /*playerStats.get(playerID).lanesSwitched
                    += Math.abs(destination.lane() - origin.lane());*/
            //playerStats.get(playerID).progressWalked += Math.abs(progressDifference);
            //System.out.println("|" + destination.progress() + "-" + origin.progress()
            // + "| = " + playerStats.get(playerID).progressWalked);
            playerStats.get(playerID).pathWalked++;
        }
    }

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

    public void incrementDamageMines(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).damageMines++;
        }
    }

    public void incrementMineCollisions(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).mineCollisions++;
        }
    }


    public void incrementRockCollisions(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).rockCollisions++;
        }
    }

    public void incrementMovementBasedOnDirection(int playerID, Direction direction)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            if(direction.isBackwards())
            {
                incrementBackwardsMovement(playerID, 1);
            }
            if(direction.isForwards())
            {
                incrementForwardMovement(playerID, 1);
            }
            if(direction.isSideways())
            {
                incrementSidewaysMovement(playerID, 1);
            }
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

    public void setPlace(int playerID)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).place = ++winnerCount;
        }
    }

    public void setRoundsPlayed(int roundsPlayed)
    {
        if(playerStatsIsSet())
        {
            this.roundsPlayed = roundsPlayed;
        }
    }

    public void collectProcessingTime(int playerID, long time)
    {
        if(playerStatsIsSet() && playerStats.get(playerID) != null)
        {
            playerStats.get(playerID).processingTimes.add(time);
        }
    }

    public Map<Integer, StatHolder> playerStats()
    {
        return playerStats;
    }

    public String findPlayerName(int playerID)
    {
        return players.stream()
                .filter(p -> p.getPlayerID() == playerID)
                .map(Player::name)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid playerID: " + playerID));
    }


    public void printStats()
    {

        System.out.println("-----------------------------------------------------");
        System.out.println("=== Game Statistics ===\n");
        System.out.println("Rounds : " + roundsPlayed);
        for (int player : playerStats.keySet())
        {
            System.out.println("Player : " + player);
            playerStats.get(player).printGameStats();
        }

    }

    private boolean playerStatsIsSet()
    {
        return playerStats != null && !playerStats.isEmpty();
    }

}