package org.model.board.stats;

import java.util.*;

import static org.model.board.stats.StatisticIndex.*;

public class AccumulatedStatistics
{

    private final Map<Integer, List<TurnStatistics>> playerStats;

    public AccumulatedStatistics(Map<Integer, List<TurnStatistics>> playerStats)
    {
        this.playerStats = playerStats;
    }

    public int finalPlace(int playerID)
    {
        return lastStatOf(playerID).finalPlace();
    }

    public int pathWalked(int playerID)
    {
        return accumulateByIndex(playerID, PATH_WALKED);
    }

    public int shipHits(int playerID)
    {
        List<StatisticIndex> involved = List.of(
            HITS_ON_SHIPS,
            ACTIVE_MINES_ON_SHIPS,
            PASSIVE_MINES_ON_SHIPS
        );
        return accumulateByMultipleIndices(playerID, involved);
    }

    public int targetedByShips(int playerID)
    {
        List<StatisticIndex> involved = List.of(
            TARGETED_BY_SHIPS,
            PASSIVE_MINE_COLLISIONS
        );
        return accumulateByMultipleIndices(playerID, involved);
    }

    public int inactiveTurns(int playerID)
    {
        return accumulateByIndex(playerID, INACTIVE_TURNS);
    }

    public int leadingTurns(int playerID)
    {
        return accumulateByIndex(playerID, LEADING_TURNS);
    }

    public int leadingRounds(int playerID)
    {
        return accumulateByIndex(playerID, LEADING_ROUNDS);
    }

    public int destroyedObstructs(int playerID)
    {
        List<StatisticIndex> involved = List.of(
            ACTIVE_MINES_ON_MINES,
            ACTIVE_MINES_ON_ROCKS,
            PASSIVE_MINES_ON_ROCKS
        );
        return accumulateByMultipleIndices(playerID, involved);
    }

    public int collidedObstructs(int playerID)
    {
        List<StatisticIndex> involved = List.of(
            ACTIVE_MINE_COLLISIONS,
            ACTIVE_ROCK_COLLISIONS,
            PASSIVE_MINE_COLLISIONS,
            PASSIVE_ROCK_COLLISIONS
        );
        return accumulateByMultipleIndices(playerID, involved);
    }

    public int turnsPlayed(int playerID)
    {
        return playerStats.get(playerID).size();
    }

    public int avgPlaceDuringMatch(int playerID)
    {
        int sum = accumulateByIndex(playerID, PLACE_AT_END_OF_TURN);
        return (int) Math.ceil(((double) sum / turnsPlayed(playerID)));
    }

    public int cardsPlayed(int playerID)
    {
        int amount = 0;
        for(TurnStatistics stat : playerStats.get(playerID))
        {
            amount += stat.cardSequence.size();
        }
        return amount;
    }

    public TurnStatistics lastStatOf(int playerID)
    {
        return playerStats.get(playerID).getLast();
    }


    private int accumulateByIndex(int playerID, StatisticIndex index)
    {
        int accumulated = 0;
        for(TurnStatistics stat : playerStats.get(playerID))
        {
            accumulated += stat.getSingleIntegerVal(index);
        }
        return accumulated;
    }

    private int accumulateByMultipleIndices(int playerID, List<StatisticIndex> indices)
    {
        int accumulated = 0;
        for(TurnStatistics stat : playerStats.get(playerID))
        {
            for(StatisticIndex index : indices)
            {
                accumulated += stat.getSingleIntegerVal(index);
            }
        }
        return accumulated;
    }


}