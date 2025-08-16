package org.controller;

import org.model.board.Coordinate;
import org.model.cards.*;
import org.model.match.Match;

import java.util.ArrayList;
import java.util.List;

public class IncompleteMove
{
    private Card lockedCard = null;
    private int totalRequiredFields = 0;
    private List<Coordinate> targets = new ArrayList<>(2);
    private List<Coordinate> possibleTargets = new ArrayList<>();

    Card lockedCard()
    {
        return lockedCard;
    }

    List<Coordinate> possibleTargets()
    {
        return possibleTargets;
    }

    boolean moveIsImpossible()
    {
        return possibleTargets.size() < totalRequiredFields;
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

    void reset()
    {
        lockedCard = null;
        targets.clear();
        totalRequiredFields = 0;
        possibleTargets.clear();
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
            reset();
            lockedCard = chosenCard;
            possibleTargets = chosenCard.possibleTargets(
                    match.board(),
                    match.currentPlayerPosition(),
                    match.currentPlayer());


            totalRequiredFields = switch (chosenCard)
            {
                case LayMines _ -> 2;
                case Ram _, Steer _, Hook _, Maneuver _ -> 1;
                default -> 0;
                // ^ Cards that don't require a target: Forward, Forward2, Broadside L, Broadside R
            };
        }
    }
}