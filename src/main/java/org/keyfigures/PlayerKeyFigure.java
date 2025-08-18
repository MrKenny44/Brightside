package org.keyfigures;

public enum PlayerKeyFigure
{
    AVERAGE_PLACE,
    FIRST_PLACE,
    SECOND_PLACE,
    THIRD_PLACE,
    FOURTH_PLACE,
    FIFTH_PLACE,
    SIXTH_PLACE,
    SEVENTH_PLACE,
    EIGHTH_PLACE,
    NINTH_PLACE,
    TENTH_PLACE,
    ELEVENTH_PLACE,
    MEDIAN_PLACE;

    /*
        next to obvious ones:
        ITERATIONS; NUMBER_INSTANCES;
     */



    public static PlayerKeyFigure place(int place)
    {
        switch (place)
        {
            case 1:
                return PlayerKeyFigure.FIRST_PLACE;
            case 2:
                return PlayerKeyFigure.SECOND_PLACE;
            case 3:
                return PlayerKeyFigure.THIRD_PLACE;
            case 4:
                return PlayerKeyFigure.FOURTH_PLACE;
            case 5:
                return PlayerKeyFigure.FIFTH_PLACE;
            case 6:
                return PlayerKeyFigure.SIXTH_PLACE;
            case 7:
                return PlayerKeyFigure.SEVENTH_PLACE;
            case 8:
                return PlayerKeyFigure.EIGHTH_PLACE;
            case 9:
                return PlayerKeyFigure.NINTH_PLACE;
            case 10:
                return PlayerKeyFigure.TENTH_PLACE;
            case 11:
                return PlayerKeyFigure.ELEVENTH_PLACE;
            default:
                throw new IllegalArgumentException("No key figure for: " + place);
        }
    }

    public static String[] stringValues()
    {
        PlayerKeyFigure[] keyFigures = PlayerKeyFigure.values();
        String[] values = new String[keyFigures.length];
        for(PlayerKeyFigure keyFigure : keyFigures)
        {
            values[keyFigure.ordinal()] = keyFigure.toString();
        }

        return values;
    }



}
