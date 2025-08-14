package org.keyfigures;

import org.model.board.stats.StatHolder;

import java.util.*;

import static org.keyfigures.KeyFigure.*;

public class KeyFigureHolder
{
    List<StatHolder> accumulatedStats;

    Map<KeyFigure, Integer> keyFigures;

    int numberOfInstances = 1;              /// Wie viele Bots derselben Strategie benutzt wurden für diese Statistik

    public KeyFigureHolder()
    {
        accumulatedStats = new ArrayList<>();
        keyFigures = new HashMap<>();
        //keyFigures.put(KeyFigure.)
    }


    void incrementNumberOfInstances(int val)
    {
        numberOfInstances += val;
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
            if(keyFigures.containsKey(KeyFigure.place(place)))
            {
                keyFigures.put(KeyFigure.place(place)
                        , keyFigures.get(KeyFigure.place(place)) + 1);
            }
            else
            {
                keyFigures.put(KeyFigure.place(place), 1);
            }
        }
        int mean = sumOfPlaces / numberOfIterations() / numberOfInstances;
        keyFigures.put(AVERAGE_PLACE, mean);

        Collections.sort(places);
        int median = places.get(places.size() / 2);
        keyFigures.put(MEDIAN_PLACE, median);
    }
















}
