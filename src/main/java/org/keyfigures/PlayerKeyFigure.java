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
        NAME, ITERATIONS; NUMBER_INSTANCES;
     */



    public static PlayerKeyFigure place(int place)
    {
		return switch(place)
		{
			case 1 -> PlayerKeyFigure.FIRST_PLACE;
			case 2 -> PlayerKeyFigure.SECOND_PLACE;
			case 3 -> PlayerKeyFigure.THIRD_PLACE;
			case 4 -> PlayerKeyFigure.FOURTH_PLACE;
			case 5 -> PlayerKeyFigure.FIFTH_PLACE;
			case 6 -> PlayerKeyFigure.SIXTH_PLACE;
			case 7 -> PlayerKeyFigure.SEVENTH_PLACE;
			case 8 -> PlayerKeyFigure.EIGHTH_PLACE;
			case 9 -> PlayerKeyFigure.NINTH_PLACE;
			case 10 -> PlayerKeyFigure.TENTH_PLACE;
			case 11 -> PlayerKeyFigure.ELEVENTH_PLACE;
			default -> throw new IllegalArgumentException("No key figure for: " + place);
		};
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
