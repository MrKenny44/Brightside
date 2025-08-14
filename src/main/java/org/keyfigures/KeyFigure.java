package org.keyfigures;

public enum KeyFigure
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




    public static KeyFigure place(int place)
    {
        switch (place)
        {
            case 1:
                return KeyFigure.FIRST_PLACE;
            case 2:
                return KeyFigure.SECOND_PLACE;
            case 3:
                return KeyFigure.THIRD_PLACE;
            case 4:
                return KeyFigure.FOURTH_PLACE;
            case 5:
                return KeyFigure.FIFTH_PLACE;
            case 6:
                return KeyFigure.SIXTH_PLACE;
            case 7:
                return KeyFigure.SEVENTH_PLACE;
            case 8:
                return KeyFigure.EIGHTH_PLACE;
            case 9:
                return KeyFigure.NINTH_PLACE;
            case 10:
                return KeyFigure.TENTH_PLACE;
            case 11:
                return KeyFigure.ELEVENTH_PLACE;
            default:
                throw new IllegalArgumentException("No key figure for: " + place);
        }
    }

}
