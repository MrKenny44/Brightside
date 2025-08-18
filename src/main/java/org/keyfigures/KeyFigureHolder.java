package org.keyfigures;

import org.model.board.stats.StatHolder;


import java.util.*;

import static org.keyfigures.PlayerKeyFigure.*;

public class KeyFigureHolder
{
    List<StatHolder> accumulatedStats;

    //Map<PlayerKeyFigure, Integer> keyFigures;
    int[] keyFigures;


    int numberOfBotsWithSameStrategy = 1;

    public KeyFigureHolder()
    {
        accumulatedStats = new ArrayList<>();
        //keyFigures = new TreeMap<>();
        keyFigures = new int[PlayerKeyFigure.values().length];
        initMapWithZeros();
        //keyFigures.put(KeyFigure.)
    }

    private void initMapWithZeros()
    {
        for (PlayerKeyFigure keyFigure : PlayerKeyFigure.values())
        {
            //keyFigures.put(keyFigure, 0);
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
            /*
            if(keyFigures.containsKey(PlayerKeyFigure.place(place)))
            {
                keyFigures.put(PlayerKeyFigure.place(place)
                        , keyFigures.get(PlayerKeyFigure.place(place)) + 1);
            }
            else
            {
                keyFigures.put(PlayerKeyFigure.place(place), 1);
            }*/
        }
        int mean = sumOfPlaces / numberOfIterations() / numberOfBotsWithSameStrategy;
        keyFigures[AVERAGE_PLACE.ordinal()] = mean;
        //keyFigures.put(AVERAGE_PLACE, mean);

        Collections.sort(places);
        int median = places.get(places.size() / 2);
        keyFigures[MEDIAN_PLACE.ordinal()] = median;
        //keyFigures.put(MEDIAN_PLACE, median);
    }
















}
