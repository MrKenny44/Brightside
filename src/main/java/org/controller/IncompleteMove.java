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
    Coordinate[] targets = null;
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

    void decrementTargetIndex()
    {
        targetIndex--;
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
}