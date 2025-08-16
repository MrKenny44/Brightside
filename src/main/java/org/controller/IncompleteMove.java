package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;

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

    boolean noCardIsLocked()
    {
        return lockedCard == null;
    }

    void lockInCard(Card card)
    {
        lockedCard = card;
    }

    void removeLockedCard()
    {
        lockedCard = null;
    }

    void incrementTargetIndex()
    {
        targetIndex++;
    }

    void resetTargetIndex()
    {
        targetIndex = 0;
    }

    void setNoPossibleTargets()
    {
        requiredFields = -1;
    }

    void setNoFieldsRequired()
    {
        requiredFields = 0;
    }

    void setRequiredFields(int required)
    {
        requiredFields = required;
    }

    List<Coordinate> possibleTargets()
    {
        return possibleTargets;
    }

    void setPossibleTargets(List<Coordinate> targets)
    {
        possibleTargets = targets;
    }

    boolean moveIsImpossible()
    {
        return possibleTargets.isEmpty() && requiredFields == -1;
    }

    boolean noPossibleTargetsExist()
    {
        return possibleTargets.isEmpty();
    }

    boolean isImpossibleToTarget(Coordinate target)
    {
        return !possibleTargets.contains(target);
    }

    void clearPossibleTargets()
    {
        possibleTargets.clear();
    }

    boolean isNowComplete()
    {
        if(noCardIsLocked() || targets == null)
            { return false; }
        else return targetIndex == targets.length;
    }

    void chooseTarget(Coordinate target)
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

    void resetTargets(int numberOfTargets)
    {
        this.targets = new Coordinate[numberOfTargets];
    }

    int getNumberOfTargets()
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
}