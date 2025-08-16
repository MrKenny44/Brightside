package org.controller;

import org.model.board.Coordinate;
import org.model.cards.*;
import org.model.match.Match;

import java.util.ArrayList;
import java.util.List;

public class IncompleteMove
{
    private Card lockedCard = null;
    private int targetIndex = 0;
    private int requiredFields = 0;
    private Coordinate[] targets = null;
    private List<Coordinate> possibleTargets = new ArrayList<>();

    Card lockedCard()
    {
        return lockedCard;
    }

    private boolean noCardIsLocked()
    {
        return lockedCard == null;
    }

    private void lockInCard(Card card)
    {
        lockedCard = card;
    }

    private void removeLockedCard()
    {
        lockedCard = null;
    }

    private void incrementTargetIndex()
    {
        targetIndex++;
    }

    private void resetTargetIndex()
    {
        targetIndex = 0;
    }

    private void setNoPossibleTargets()
    {
        requiredFields = -1;
    }

    private void setNoFieldsRequired()
    {
        requiredFields = 0;
    }

    private void setRequiredFields(int required)
    {
        requiredFields = required;
    }

    List<Coordinate> possibleTargets()
    {
        return possibleTargets;
    }

    private void setPossibleTargets(List<Coordinate> targets)
    {
        possibleTargets = targets;
    }

    boolean moveIsImpossible()
    {
        return possibleTargets.isEmpty() && requiredFields == -1;
    }

    private boolean noPossibleTargetsExist()
    {
        return possibleTargets.isEmpty();
    }

    private boolean isImpossibleToTarget(Coordinate target)
    {
        return !possibleTargets.contains(target);
    }

    private void clearPossibleTargets()
    {
        possibleTargets.clear();
    }

    boolean isNowComplete()
    {
        if(noCardIsLocked() || targets == null)
            { return false; }
        else return targetIndex == targets.length;
    }

    private void chooseTarget(Coordinate target)
    {
        targets[targetIndex] = target;
        if(!isNowComplete())
            { incrementTargetIndex(); }
    }

    int stillRequiredFields()
    {
        return requiredFields - targetIndex;
    }

    void reset()
    {
        removeLockedCard();
		targets = null;
		resetTargetIndex();
		setNoFieldsRequired();
		clearPossibleTargets();
    }

    private void resetTargets(int numberOfTargets)
    {
        this.targets = new Coordinate[numberOfTargets];
    }

    private void setNumberOfTargets(int numberOfTargets)
    {
        resetTargets(numberOfTargets);
        setRequiredFields(getNumberOfTargets());
    }

    private int getNumberOfTargets()
    {
        return targets.length;
    }

    Coordinate[] getTargets()
    {
        return targets;
    }

    void setOrUnsetTarget(Coordinate target)
    {
        if(noCardIsLocked())
            { return; }

        if(isImpossibleToTarget(target))
            { return; }

        for(int i = 0; i < targets.length && targets.length > 1; i++)
        {
            // Remove the target, if changed mind (e.g., taking mine back)
            if(targets[i] != null && targets[i].equals(target))
            {
                targets[i] = null;
                targets = removeEmptyElements();
                targetIndex--;
                return;
            }
        }
        chooseTarget(target);
    }

    private Coordinate[] removeEmptyElements()
	{
		Coordinate[] targetsCpy = new Coordinate[targets.length];
		int indexCpy = 0;
		for (Coordinate target : targets)
		{
			if (target != null)
			    { targetsCpy[indexCpy++] = target; }
		}
		return targetsCpy;
	}

	void chooseCard(Card chosenCard, Match match)
    {
        if(match.isRunning())
        {
            reset();
            lockInCard(chosenCard);
            setPossibleTargets(chosenCard.possibleTargets(
                match.board(),
                match.currentPlayerPosition(),
                match.currentPlayer())
            );

            if(noPossibleTargetsExist())
                { setNoPossibleTargets(); }
            else
            {
                switch (chosenCard)
                {
                    case LayMines _ -> setNumberOfTargets(2);
                    case Ram _, Steer _, Hook _, Maneuver _
                            -> setNumberOfTargets(1);
                    default ->
                    {
                        // Cards that don't require a target: Forward, Forward2, Broadside L, Broadside R
                        setNumberOfTargets(0);
                    }
                }
            }
        }
    }
}