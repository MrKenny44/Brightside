package org.keyfigures;

import org.model.board.stats.StatHolder;


import java.util.*;

import static org.keyfigures.PlayerKeyFigure.*;

public class KeyFigureHolder
{
    List<StatHolder> accumulatedStats;

    int[] keyFigures;

    int numberOfBotsWithSameStrategy = 1;

    public KeyFigureHolder()
    {
        accumulatedStats = new ArrayList<>();
        keyFigures = new int[PlayerKeyFigure.values().length];
        initMapWithZeros();
    }

    private void initMapWithZeros()
    {
        for (PlayerKeyFigure keyFigure : PlayerKeyFigure.values())
        {
            keyFigures[keyFigure.ordinal()] = 0;
        }
    }


    void incrementNumberOfBotsWithSameStrategy(int val)
    {
        numberOfBotsWithSameStrategy += val;
    }

    void passKeyFigures(StatHolder stats)
    {
        this.accumulatedStats.add(stats);
    }

    void createKeyFigures()
    {
        place();
    }

    private int numberOfIterations()
    {
        return accumulatedStats.size();
    }

    private void place()
    {
        int sumOfPlaces = 0;
        List<Integer> places = new ArrayList<>();
        for(StatHolder stats : accumulatedStats)
        {
            int place = stats.place();
            sumOfPlaces += place;
            places.add(place);
            keyFigures[PlayerKeyFigure.place(place).ordinal()]++;
        }
        int mean = sumOfPlaces / numberOfIterations() / numberOfBotsWithSameStrategy;
        keyFigures[AVERAGE_PLACE.ordinal()] = mean;

        Collections.sort(places);
        int median = places.get(places.size() / 2);
        keyFigures[MEDIAN_PLACE.ordinal()] = median;
    }
















}
