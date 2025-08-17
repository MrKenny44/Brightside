package org.controller;

import org.model.board.Coordinate;
import org.model.cards.*;
import org.model.match.Match;

import java.util.ArrayList;
import java.util.List;

public class IncompleteMove
{
    private Card lockedCard = null;
    int totalRequiredFields = 0;
    private List<Coordinate> targets = new ArrayList<>(2);

    Card chosenCard()
    {
        return lockedCard;
    }

    boolean isNowComplete()
    {
        if(lockedCard == null)
            { return false; }
        else return stillRequiredFields() == 0;
    }

    int stillRequiredFields()
    {
        return totalRequiredFields - targets.size();
    }

    Coordinate[] targets()
    {
        if(targets.isEmpty())
            { return null; }
        else
           { return targets.toArray(Coordinate[]::new); }
    }

    void setOrUnsetTarget(Coordinate target)
    {
        if(targets.contains(target))
            { targets.remove(target); }
        else if(stillRequiredFields() > 0)
            { targets.add(target); }
    }

	void chooseCard(Card chosenCard, Match match)
    {
        if(match.isRunning())
        {
            targets.clear();
            lockedCard = chosenCard;
            totalRequiredFields = switch (chosenCard)
            {
                case LayMines _ -> 2;
                case Ram _, Steer _, Hook _, Maneuver _ -> 1;
                default -> 0;
                // ^ Cards that don't require a target: Forward, Forward2, Broadside L, Broadside R
            };
        }
    }

    public int totalRequiredFields() {
        return totalRequiredFields;
    }
}